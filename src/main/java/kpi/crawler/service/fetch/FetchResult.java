package kpi.crawler.service.fetch;

/** Результат завантаження сторінки. */
public record FetchResult(String url, int statusCode, String html, String contentType,
                          boolean fromCache, String error) {

    public static FetchResult ok(String url, int status, String html, String contentType) {
        return new FetchResult(url, status, html, contentType, false, null);
    }

    public static FetchResult failed(String url, int status, String error) {
        return new FetchResult(url, status, "", "", false, error);
    }

    public boolean ok() {
        return error == null && statusCode >= 200 && statusCode < 300;
    }

    public FetchResult asCached() {
        return new FetchResult(url, statusCode, html, contentType, true, error);
    }
}
