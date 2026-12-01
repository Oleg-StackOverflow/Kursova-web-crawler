package kpi.crawler.service.filter;

import kpi.crawler.util.Urls;

// Відхиляє посилання на інші сайти.
public class SameHostHandler extends LinkHandler {
    @Override
    protected boolean rejects(String url, CrawlContext ctx) {
        return !Urls.netloc(url).equals(ctx.getStartHost());
    }

    @Override
    protected String reason() {
        return "зовнішній сайт";
    }
}
