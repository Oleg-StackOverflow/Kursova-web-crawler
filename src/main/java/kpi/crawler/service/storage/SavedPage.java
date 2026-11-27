package kpi.crawler.service.storage;

/** Запис для змісту index.html: файл, заголовок, адреса, кількість входжень. */
public record SavedPage(String path, String title, String url, int matches) {
}
