package kpi.crawler.service;

import kpi.crawler.model.CrawlTask;

/** Рядок переліку завдань: завдання, кількість сторінок і входжень. */
public class TaskRow {
    private final CrawlTask task;
    private final long pages;
    private final long matches;

    public TaskRow(CrawlTask task, long pages, long matches) {
        this.task = task;
        this.pages = pages;
        this.matches = matches;
    }

    public CrawlTask getTask() { return task; }
    public long getPages() { return pages; }
    public long getMatches() { return matches; }
}
