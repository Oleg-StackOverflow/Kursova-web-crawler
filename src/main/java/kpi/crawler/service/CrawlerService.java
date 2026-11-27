package kpi.crawler.service;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.regex.Pattern;

import kpi.crawler.model.CrawlTask;
import kpi.crawler.model.Link;
import kpi.crawler.model.Page;
import kpi.crawler.model.PageMetadata;
import kpi.crawler.model.Site;
import kpi.crawler.model.TaskStatus;
import kpi.crawler.model.TermMatch;
import kpi.crawler.repository.MatchWithUrl;
import kpi.crawler.repository.UnitOfWork;
import kpi.crawler.service.parse.ParsedLink;
import kpi.crawler.service.parse.TermHit;
import kpi.crawler.service.storage.HtmlStorage;
import kpi.crawler.service.storage.SavedPage;
import kpi.crawler.util.Html;
import kpi.crawler.util.Urls;

/** Бізнес-логіка сканування: обхід сайту в ширину з обмеженням глибини та кількості сторінок. */
public class CrawlerService {
    private static final Pattern BINARY = Pattern.compile(
            "\\.(pdf|jpe?g|png|gif|svg|webp|zip|rar|7z|exe|mp[34]|avi|docx?|xlsx?|pptx?|css|js)$",
            Pattern.CASE_INSENSITIVE);

    private final UnitOfWork uow;
    private final PageAnalyser analyser;
    private final HtmlStorage storage;

    public CrawlerService(UnitOfWork uow, PageAnalyser analyser, HtmlStorage storage) {
        this.uow = uow;
        this.analyser = analyser;
        this.storage = storage;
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

    // ---------- варіант використання «Запустити сканування» ----------
    public CrawlTask run(long taskId) {
        CrawlTask task = getTask(taskId);
        if (task.getStatus() != TaskStatus.NEW) {
            throw new IllegalStateException("Завдання вже виконано");
        }
        task.start();
        task.setOutputDir(storage.taskDir(task.getId()).toString());
        uow.tasks.update(task);

        Deque<QueueItem> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        Set<String> queued = new HashSet<>();
        List<SavedPage> saved = new ArrayList<>();
        String startHost = Urls.netloc(task.getStartUrl());
        queue.add(new QueueItem(task.getStartUrl(), 0));
        queued.add(task.getStartUrl());
        try {
            while (!queue.isEmpty() && visited.size() < task.getMaxPages()) {
                QueueItem item = queue.poll();
                queued.remove(item.url());
                visited.add(item.url());
                PageResult result = analyser.analyse(item.url(), task.getSearchTerm());
                Page page = persist(task, result, item.depth());
                if (page == null) {
                    continue;
                }
                saved.add(new SavedPage(page.getSavedPath(), page.getTitle(), page.getUrl(), result.matches().size()));
                for (ParsedLink link : result.links()) {
                    String url = link.url();
                    boolean accept = item.depth() + 1 <= task.getMaxDepth()
                            && Urls.isHttp(url)
                            && Urls.netloc(url).equals(startHost)
                            && !BINARY.matcher(Urls.path(url)).find()
                            && !visited.contains(url) && !queued.contains(url);
                    if (accept) {
                        queue.add(new QueueItem(url, item.depth() + 1));
                        queued.add(url);
                    }
                }
            }
            storage.writeIndex(task.getId(), task.getSearchTerm(), saved);
            task.finish(true);
        } catch (RuntimeException e) {
            task.finish(false);
            throw e;
        } finally {
            uow.tasks.update(task);
        }
        return task;
    }

    /** Зберегти результат аналізу сторінки у файл і БД. */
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

    public void deleteTask(long taskId) {
        uow.tasks.delete(taskId);
    }
}
