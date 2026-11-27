package kpi.crawler.service.parse;

/** Посилання, знайдене на сторінці. */
public record ParsedLink(String url, String text, boolean internal) {
}
