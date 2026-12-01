package kpi.crawler.service.filter;

import java.util.LinkedHashMap;
import java.util.Map;

// Клієнт ланцюжка: будує ланцюжок обробників і рахує, хто скільки посилань відхилив.
public class LinkFilterChain {
    public static final String ACCEPTED = "прийнято";

    private final LinkHandler first;
    private Map<String, Integer> stats = new LinkedHashMap<>();

    public LinkFilterChain() {
        this(defaultChain());
    }

    public LinkFilterChain(LinkHandler first) {
        this.first = first;
    }

    // Дешеві перевірки стоять першими, щоб відсіяти більшість посилань одразу.
    public static LinkHandler defaultChain() {
        LinkHandler head = new DepthHandler();
        head.setNext(new SchemeHandler())
                .setNext(new SameHostHandler())
                .setNext(new FileTypeHandler())
                .setNext(new TrapHandler())
                .setNext(new DuplicateHandler());
        return head;
    }

    public boolean accept(String url, CrawlContext ctx) {
        FilterDecision decision = first.handle(url, ctx);
        stats.merge(decision.accepted() ? ACCEPTED : decision.reason(), 1, Integer::sum);
        return decision.accepted();
    }

    public Map<String, Integer> getStats() {
        return stats;
    }

    public void setStats(Map<String, Integer> stats) {
        this.stats = stats;
    }
}
