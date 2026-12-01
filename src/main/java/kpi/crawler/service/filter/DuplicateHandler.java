package kpi.crawler.service.filter;

// Відхиляє адреси, які вже відвідано або які вже стоять у черзі
public class DuplicateHandler extends LinkHandler {
    @Override
    protected boolean rejects(String url, CrawlContext ctx) {
        return ctx.getVisited().contains(url) || ctx.getQueued().contains(url);
    }

    @Override
    protected String reason() {
        return "вже відвідано або стоїть у черзі";
    }
}
