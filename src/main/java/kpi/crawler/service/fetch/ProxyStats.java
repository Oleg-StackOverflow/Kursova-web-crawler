package kpi.crawler.service.fetch;

import java.util.Map;
import java.util.TreeMap;

/** Статистика роботи проксі (для форми «Статистика»). */
public class ProxyStats {
    private int requests;
    private int cacheHits;
    private int blockedByRobots;
    private int realFetches;
    private final Map<String, Integer> perHost = new TreeMap<>();

    synchronized void request() { requests++; }
    synchronized void cacheHit() { cacheHits++; }
    synchronized void blocked() { blockedByRobots++; }

    synchronized void realFetch(String host) {
        realFetches++;
        perHost.merge(host, 1, Integer::sum);
    }

    public synchronized int getRequests() { return requests; }
    public synchronized int getCacheHits() { return cacheHits; }
    public synchronized int getBlockedByRobots() { return blockedByRobots; }
    public synchronized int getRealFetches() { return realFetches; }
    public synchronized Map<String, Integer> getPerHost() { return new TreeMap<>(perHost); }
}
