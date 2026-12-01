package kpi.crawler.service.filter;

// Відхиляє посилання, що вийшли б за межу максимальної глибини
public class DepthHandler extends LinkHandler {
    @Override
    protected boolean rejects(String url, CrawlContext ctx) {
        return ctx.getDepth() + 1 > ctx.getMaxDepth();
    }

    @Override
    protected String reason() {
        return "перевищено максимальну глибину";
    }
}
