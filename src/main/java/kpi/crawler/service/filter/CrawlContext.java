package kpi.crawler.service.filter;

import java.util.HashSet;
import java.util.Set;

// Дані, потрібні обробникам ланцюжка для прийняття рішення
public class CrawlContext {
    private final String startHost;
    private int depth;
    private final int maxDepth;
    private Set<String> visited = new HashSet<>();
    private Set<String> queued = new HashSet<>();

    public CrawlContext(String startHost, int depth, int maxDepth) {
        this.startHost = startHost;
        this.depth = depth;
        this.maxDepth = maxDepth;
    }

    public String getStartHost() { return startHost; }
    public int getDepth() { return depth; }
    public void setDepth(int depth) { this.depth = depth; }
    public int getMaxDepth() { return maxDepth; }
    public Set<String> getVisited() { return visited; }
    public void setVisited(Set<String> visited) { this.visited = visited; }
    public Set<String> getQueued() { return queued; }
    public void setQueued(Set<String> queued) { this.queued = queued; }
}
