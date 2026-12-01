package kpi.crawler.service.filter;

import kpi.crawler.util.Urls;

// Пропускає лише адреси http/https.
public class SchemeHandler extends LinkHandler {
    @Override
    protected boolean rejects(String url, CrawlContext ctx) {
        return !Urls.isHttp(url);
    }

    @Override
    protected String reason() {
        return "непідтримувана схема (не http/https)";
    }
}
