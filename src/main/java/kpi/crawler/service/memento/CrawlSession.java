package kpi.crawler.service.memento;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import kpi.crawler.model.CrawlTask;
import kpi.crawler.model.Times;
import kpi.crawler.service.QueueItem;
import kpi.crawler.service.filter.CrawlContext;
import kpi.crawler.service.storage.SavedPage;
import kpi.crawler.util.Urls;

/*
 Лабораторна робота №6 — шаблон «Memento» (Знімок).
 
 CrawlSession   — Originator: поточний стан обходу (черга, відвідані адреси, збережені
                  сторінки, статистика фільтрів); створює знімок і відновлюється з нього;
 CrawlMemento   — Memento: незмінний знімок стану;
 CrawlCaretaker — Caretaker: зберігає знімки в БД, але не читає їхній вміст.
 */
public class CrawlSession {
    private static final ObjectMapper JSON = new ObjectMapper();

    private final long taskId;
    private final int maxPages;
    private Deque<QueueItem> queue = new ArrayDeque<>();
    private final CrawlContext ctx;
    private List<SavedPage> saved = new ArrayList<>();
    private Map<String, Integer> filterStats = new LinkedHashMap<>();

    public CrawlSession(CrawlTask task) {
        this.taskId = task.getId();
        this.maxPages = task.getMaxPages();
        this.ctx = new CrawlContext(Urls.netloc(task.getStartUrl()), 0, task.getMaxDepth());
        queue.add(new QueueItem(task.getStartUrl(), 0));
        ctx.getQueued().add(task.getStartUrl());
    }

    // ---------- робота з чергою ----------
    public boolean hasWork() {
        return !queue.isEmpty() && ctx.getVisited().size() < maxPages;
    }

    public QueueItem nextUrl() {
        QueueItem item = queue.poll();
        ctx.getQueued().remove(item.url());
        ctx.getVisited().add(item.url());
        ctx.setDepth(item.depth());
        return item;
    }

    public void enqueue(String url, int depth) {
        queue.add(new QueueItem(url, depth));
        ctx.getQueued().add(url);
    }

    public int pagesDone() {
        return ctx.getVisited().size();
    }

    public CrawlContext getContext() { return ctx; }
    public List<SavedPage> getSaved() { return saved; }
    public Map<String, Integer> getFilterStats() { return filterStats; }

    // ---------- шаблон Memento ----------
    public CrawlMemento save() {
        SessionState state = new SessionState(new ArrayList<>(queue), new ArrayList<>(new TreeSet<>(ctx.getVisited())),
                new ArrayList<>(new TreeSet<>(ctx.getQueued())), new ArrayList<>(saved), new LinkedHashMap<>(filterStats));
        try {
            return new CrawlMemento(taskId, pagesDone(), queue.size(), Times.nowIso(), JSON.writeValueAsString(state));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Не вдалося зберегти знімок", e);
        }
    }

    public void restore(CrawlMemento memento) {
        if (memento.getTaskId() != taskId) {
            throw new IllegalArgumentException("Знімок належить іншому завданню");
        }
        SessionState state;
        try {
            state = JSON.readValue(memento.state(), SessionState.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Пошкоджений знімок", e);
        }
        queue = new ArrayDeque<>(state.queue());
        ctx.setVisited(new HashSet<>(state.visited()));
        ctx.setQueued(new HashSet<>(state.queued()));
        saved = new ArrayList<>(state.saved());
        filterStats = new LinkedHashMap<>(state.filterStats());
    }
}
