package kpi.crawler.service;

import java.nio.charset.StandardCharsets;

import kpi.crawler.service.fetch.FetchResult;
import kpi.crawler.service.fetch.PageFetcher;
import kpi.crawler.service.parse.PageParser;
import kpi.crawler.service.parse.ParsedPage;
import kpi.crawler.service.parse.TermFinder;

/** Аналіз однієї сторінки: завантаження, розбір, очищення, пошук терміну. */
public class PageAnalyser {
    private final PageFetcher fetcher;
    private final PageParser parser;
    private final TermFinder finder;
    private volatile String nodeId = "local";

    public PageAnalyser(PageFetcher fetcher, PageParser parser, TermFinder finder) {
        this.fetcher = fetcher;
        this.parser = parser;
        this.finder = finder;
    }

    public PageResult analyse(String url, String term) {
        FetchResult fetched = fetcher.fetch(url);
        if (!fetched.ok() || !fetched.contentType().contains("html")) {
            return PageResult.failed(url, fetched.statusCode(), nodeId);
        }
        ParsedPage parsed = parser.parse(fetched.html(), url);
        return new PageResult(url, true, fetched.statusCode(), parsed.title(),
                fetched.html().getBytes(StandardCharsets.UTF_8).length, parsed.removed(), parsed.cleanHtml(),
                parsed.links(), parsed.metadata(), finder.find(parsed.text(), term), nodeId);
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }
}
