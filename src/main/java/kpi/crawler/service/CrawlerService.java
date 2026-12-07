package kpi.crawler.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import kpi.crawler.model.CrawlTask;
import kpi.crawler.model.Link;
import kpi.crawler.model.Page;
import kpi.crawler.model.PageMetadata;
import kpi.crawler.model.Site;
import kpi.crawler.model.TaskStatus;
import kpi.crawler.model.TermMatch;
import kpi.crawler.p2p.LocalDispatcher;
import kpi.crawler.p2p.WorkDispatcher;
import kpi.crawler.repository.MatchWithUrl;
import kpi.crawler.repository.UnitOfWork;
import kpi.crawler.service.filter.LinkFilterChain;
import kpi.crawler.service.memento.CrawlCaretaker;
import kpi.crawler.service.memento.CrawlMemento;
import kpi.crawler.service.memento.CrawlSession;
import kpi.crawler.service.parse.ParsedLink;
import kpi.crawler.service.parse.TermHit;
import kpi.crawler.service.sitemap.SectionNode;
import kpi.crawler.service.sitemap.SiteMapBuilder;
import kpi.crawler.service.storage.HtmlStorage;
import kpi.crawler.service.storage.SavedPage;
import kpi.crawler.util.Html;
import kpi.crawler.util.Urls;

// Бізнес-логіка сканування: обхід сайту в ширину з обмеженням глибини та кількості сторінок.
public class CrawlerService {
    private final UnitOfWork uow;
    private final PageAnalyser analyser;
    private final HtmlStorage storage;
    private final CrawlCaretaker caretaker;               // зберігає знімки стану
    private final WorkDispatcher localDispatcher;
    private WorkDispatcher p2pDispatcher;

    public CrawlerService(UnitOfWork uow, PageAnalyser analyser, HtmlStorage storage) {
        this.uow = uow;
        this.analyser = analyser;
        this.storage = storage;
        this.caretaker = new CrawlCaretaker(uow.db());
        this.localDispatcher = new LocalDispatcher(analyser);
    }

    // Задається, якщо вузол працює в P2P-мережі.
    public void setP2pDispatcher(WorkDispatcher p2pDispatcher) {
        this.p2pDispatcher = p2pDispatcher;
    }

    // ---------- варіант використання «Створити завдання» ----------
    public CrawlTask createTask(String startUrl, String term, int maxDepth, int maxPages) {
        String url = startUrl == null ? "" : startUrl.trim();
        if (!Urls.isHttp(url)) {
            throw new IllegalArgumentException("Адреса повинна починатися з http:// або https://");
        }
        if (term == null || term.isBlank()) {
            throw new IllegalArgumentException("Вкажіть термін для пошуку");
        }
        return uow.tasks.add(new CrawlTask(url, term.trim(), Math.max(0, maxDepth), Math.max(1, maxPages)));
    }

    // ---------- варіанти використання «Запустити» і «Відновити сканування» ----------
    public CrawlTask run(long taskId) {
        return run(taskId, 0);
    }

    /*
     Сканує не більше batch сторінок за запуск (0 — до кінця).
     Якщо ліміт вичерпано, стан сесії зберігається у знімок і завдання стає PAUSED;
     повторний виклик для PAUSED/FAILED завдання відновлює сесію з останнього знімка.
     */
    public CrawlTask run(long taskId, int batch) {
        return run(taskId, batch, false);
    }

    // distributed = true — сторінки аналізують усі живі вузли P2P-мережі (лаб. 9).
    public CrawlTask run(long taskId, int batch, boolean distributed) {
        CrawlTask task = getTask(taskId);
        CrawlSession session = new CrawlSession(task);
        if (task.canResume()) {
            CrawlMemento memento = caretaker.last(task.getId())
                    .orElseThrow(() -> new NoSuchElementException("Для цього завдання немає збереженого знімка"));
            session.restore(memento);                         // Originator відновлює свій стан
        } else if (task.getStatus() != TaskStatus.NEW) {
            throw new IllegalStateException("Завдання вже виконано");
        }
        task.start();
        task.setOutputDir(storage.taskDir(task.getId()).toString());
        uow.tasks.update(task);

        LinkFilterChain chain = new LinkFilterChain();       // ланцюжок обробників вирішує, які посилання сканувати
        chain.setStats(session.getFilterStats());
        WorkDispatcher dispatcher = distributed && p2pDispatcher != null ? p2pDispatcher : localDispatcher;
        int processed = 0;
        try {
            while (session.hasWork()) {
                if (batch > 0 && processed >= batch) {        // ліміт запуску вичерпано — пауза
                    caretaker.push(session.save());
                    task.pause();
                    return task;
                }
                int limit = dispatcher.capacity();            // пакет адрес для одного кроку
                if (batch > 0) {
                    limit = Math.min(limit, batch - processed);
                }
                List<QueueItem> chunk = new ArrayList<>();
                while (session.hasWork() && chunk.size() < limit) {
                    chunk.add(session.nextUrl());
                }
                processed += chunk.size();
                Map<String, Integer> depthOf = new HashMap<>();
                List<String> urls = new ArrayList<>();
                for (QueueItem item : chunk) {
                    depthOf.put(item.url(), item.depth());
                    urls.add(item.url());
                }
                for (PageResult result : dispatcher.analyse(urls, task.getSearchTerm())) {
                    int depth = depthOf.getOrDefault(result.url(), 0);
                    Page page = persist(task, result, depth);
                    if (page == null) {
                        continue;
                    }
                    session.getSaved().add(new SavedPage(page.getSavedPath(), page.getTitle(), page.getUrl(),
                            result.matches().size()));
                    session.getContext().setDepth(depth);
                    for (ParsedLink link : result.links()) {
                        if (chain.accept(link.url(), session.getContext())) {
                            session.enqueue(link.url(), depth + 1);
                        }
                    }
                }
            }
            storage.writeIndex(task.getId(), task.getSearchTerm(), session.getSaved());
            caretaker.push(session.save());                   // фінальний знімок (статистика фільтрів)
            task.finish(true);
        } catch (RuntimeException e) {
            caretaker.push(session.save());                   // контрольна точка для відновлення після збою
            task.finish(false);
            throw e;
        } finally {
            uow.tasks.update(task);
        }
        return task;
    }

    // Зберегти результат аналізу сторінки у файл і БД.
    protected Page persist(CrawlTask task, PageResult result, int depth) {
        if (!result.ok()) {
            return null;
        }
        Site site = touchSite(result.url());
        String path = storage.savePage(task.getId(), result.url(), result.title(), result.cleanHtml(),
                result.matches());
        Page page = new Page(task.getId(), site.getId(), result.url(), depth);
        page.setTitle(result.title());
        page.setStatusCode(result.statusCode());
        page.setSizeBytes(result.sizeBytes());
        page.setRemovedElements(result.removed());
        page.setSavedPath(path);
        page.setNode(result.node());
        uow.pages.add(page);
        for (Map.Entry<String, String> m : result.metadata().entrySet()) {
            uow.metadata.add(new PageMetadata(page.getId(), m.getKey(), m.getValue()));
        }
        for (ParsedLink link : result.links()) {
            String text = link.text().length() > 200 ? link.text().substring(0, 200) : link.text();
            uow.links.add(new Link(page.getId(), link.url(), text, link.internal()));
        }
        for (TermHit hit : result.matches()) {
            uow.matches.add(new TermMatch(page.getId(), task.getSearchTerm(), hit.snippet(), hit.position()));
        }
        return page;
    }

    private Site touchSite(String url) {
        String host = Urls.netloc(url);
        Site site = uow.sites.getByDomain(host)
                .orElseGet(() -> uow.sites.add(new Site(host, Urls.scheme(url) + "://" + host)));
        site.registerVisit(1);
        uow.sites.update(site);
        return site;
    }

    // ---------- читання даних для веб-форм ----------
    public CrawlTask getTask(long taskId) {
        return uow.tasks.getById(taskId)
                .orElseThrow(() -> new NoSuchElementException("Завдання " + taskId + " не знайдено"));
    }

    public List<TaskRow> taskRows() {
        List<TaskRow> rows = new ArrayList<>();
        for (CrawlTask t : uow.tasks.latest(100)) {
            rows.add(new TaskRow(t, uow.pages.countByTask(t.getId()), uow.matches.countByTask(t.getId())));
        }
        return rows;
    }

    public List<Page> pages(long taskId) {
        return uow.pages.getByTask(taskId);
    }

    public List<MatchRow> matchRows(long taskId) {
        List<MatchRow> rows = new ArrayList<>();
        for (MatchWithUrl m : uow.matches.getByTask(taskId)) {
            rows.add(new MatchRow(m.getPageUrl(), Html.highlight(m.getMatch().getSnippet(), m.getMatch().getTerm())));
        }
        return rows;
    }

    // Статистика рішень ланцюжка обробників, від найчастішого.
    public Map<String, Integer> filterStats(long taskId) {
        Map<String, Integer> sorted = new LinkedHashMap<>();
        Optional<CrawlMemento> last = caretaker.last(taskId);
        if (last.isEmpty()) {
            return sorted;
        }
        CrawlSession session = new CrawlSession(getTask(taskId));
        session.restore(last.get());
        session.getFilterStats().entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .forEach(e -> sorted.put(e.getKey(), e.getValue()));
        return sorted;
    }

    // Дерево розділів і сторінок завдання (шаблон Composite).
    public SectionNode siteMap(long taskId) {
        CrawlTask task = getTask(taskId);
        Map<Long, Integer> counts = new HashMap<>();
        for (MatchWithUrl m : uow.matches.getByTask(taskId)) {
            counts.merge(m.getMatch().getPageId(), 1, Integer::sum);
        }
        return new SiteMapBuilder().build(Urls.netloc(task.getStartUrl()), uow.pages.getByTask(taskId), counts);
    }

    // Історія знімків стану завдання.
    public List<CrawlMemento> snapshots(long taskId) {
        return caretaker.history(taskId);
    }

    public void deleteTask(long taskId) {
        uow.tasks.delete(taskId);
    }
}
