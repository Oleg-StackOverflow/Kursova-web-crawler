package kpi.crawler.service;

/** Адреса в черзі сканування разом із глибиною. */
public record QueueItem(String url, int depth) {
}
