package kpi.crawler.service.fetch;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Logger;

import kpi.crawler.util.Urls;

/**
 * Лабораторна робота №4 — шаблон «Proxy» (Замісник).
 *
 * PageFetcher      — Subject: спільний інтерфейс для клієнта (CrawlerService);
 * HttpPageFetcher  — RealSubject: реальне завантаження сторінки по HTTP;
 * PageFetcherProxy — Proxy: контролює доступ до реального об'єкта, не змінюючи інтерфейсу:
 *   кеш (повторна адреса не йде в мережу), перевірка robots.txt (захисний проксі),
 *   затримка між запитами до одного хоста (ввічливе сканування), журнал і статистика.
 */
public class PageFetcherProxy implements PageFetcher {
    private static final Logger LOG = Logger.getLogger(PageFetcherProxy.class.getName());

    private final PageFetcher real;
    private final long delayMillis;
    private final boolean respectRobots;
    private final Map<String, FetchResult> cache;
    private final Map<String, RobotsRules> robots = new HashMap<>();
    private final Map<String, Long> nextAllowed = new HashMap<>();
    private final ProxyStats stats = new ProxyStats();

    public PageFetcherProxy(PageFetcher real, long delayMillis, boolean respectRobots, int cacheSize) {
        this.real = real;
        this.delayMillis = delayMillis;
        this.respectRobots = respectRobots;
        // LinkedHashMap з порядком вставки: при переповненні видаляється найстаріший запис
        this.cache = new LinkedHashMap<>(16, 0.75f, false) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, FetchResult> eldest) {
                return size() > cacheSize;
            }
        };
    }

    public PageFetcherProxy(PageFetcher real, long delayMillis) {
        this(real, delayMillis, true, 500);
    }

    @Override
    public FetchResult fetch(String url) {
        stats.request();
        String host = Urls.netloc(url);

        FetchResult cached;                                   // 1. кеш
        synchronized (cache) {
            cached = cache.get(url);
        }
        if (cached != null) {
            stats.cacheHit();
            LOG.info("CACHE  " + url);
            return cached.asCached();
        }

        if (respectRobots && !allowed(url)) {                 // 2. robots.txt
            stats.blocked();
            LOG.warning("ROBOTS " + url);
            return FetchResult.failed(url, 403, "Заборонено правилами robots.txt");
        }

        throttle(host);                                       // 3. ліміт частоти запитів
        FetchResult result = real.fetch(url);                 // 4. делегування реальному об'єкту
        stats.realFetch(host);
        LOG.info("FETCH  " + url + " -> " + result.statusCode());

        if (result.ok()) {
            synchronized (cache) {
                cache.put(url, result);
            }
        }
        return result;
    }

    public ProxyStats getStats() {
        return stats;
    }

    // ---------- допоміжні методи проксі ----------
    private boolean allowed(String url) {
        String root = Urls.scheme(url) + "://" + Urls.netloc(url);
        RobotsRules rules;
        synchronized (robots) {
            rules = robots.get(root);
        }
        if (rules == null) {
            FetchResult file = real.fetch(root + "/robots.txt");
            rules = file.ok() ? RobotsRules.parse(file.html(), USER_AGENT) : RobotsRules.allowAll();
            synchronized (robots) {
                robots.put(root, rules);
            }
        }
        String query = Urls.query(url);
        return rules.allowed(Urls.path(url) + (query.isEmpty() ? "" : "?" + query));
    }

    private void throttle(String host) {
        long wait;
        synchronized (nextAllowed) {
            long now = System.currentTimeMillis();
            long slot = Math.max(now, nextAllowed.getOrDefault(host, 0L));
            nextAllowed.put(host, slot + delayMillis);
            wait = slot - now;
        }
        if (wait > 0) {
            try {
                Thread.sleep(wait);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
