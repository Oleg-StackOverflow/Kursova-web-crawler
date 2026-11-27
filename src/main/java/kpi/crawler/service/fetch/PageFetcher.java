package kpi.crawler.service.fetch;

/** Завантаження сторінки за адресою. */
public interface PageFetcher {
    String USER_AGENT = "KPI-WebCrawler/1.0";

    FetchResult fetch(String url);
}
