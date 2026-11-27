package kpi.crawler.service.fetch;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;

/** Реальне завантаження сторінки по HTTP (java.net.http.HttpClient). */
public class HttpPageFetcher implements PageFetcher {
    private final HttpClient client;
    private final Duration timeout;

    public HttpPageFetcher() {
        this(Duration.ofSeconds(10));
    }

    public HttpPageFetcher(Duration timeout) {
        this.timeout = timeout;
        this.client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(timeout)
                .build();
    }

    @Override
    public FetchResult fetch(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(timeout)
                    .header("User-Agent", USER_AGENT)
                    .GET().build();
            HttpResponse<byte[]> resp = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
            String header = resp.headers().firstValue("Content-Type").orElse("text/html");
            String contentType = header.split(";")[0].trim().toLowerCase(Locale.ROOT);
            String body = new String(resp.body(), charsetOf(header));
            if (resp.statusCode() >= 400) {
                return FetchResult.failed(url, resp.statusCode(), "HTTP " + resp.statusCode());
            }
            return FetchResult.ok(url, resp.statusCode(), body, contentType);
        } catch (IOException | IllegalArgumentException e) {
            return FetchResult.failed(url, 0, e.toString());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return FetchResult.failed(url, 0, "перервано");
        }
    }

    private static Charset charsetOf(String contentType) {
        for (String part : contentType.split(";")) {
            String p = part.trim();
            if (p.toLowerCase(Locale.ROOT).startsWith("charset=")) {
                try {
                    return Charset.forName(p.substring(8).replace("\"", "").trim());
                } catch (RuntimeException e) {
                    break;
                }
            }
        }
        return StandardCharsets.UTF_8;
    }
}
