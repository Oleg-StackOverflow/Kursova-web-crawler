package kpi.crawler.service;

import java.util.List;
import java.util.Map;

import kpi.crawler.service.parse.ParsedLink;
import kpi.crawler.service.parse.TermHit;

/**
 * Результат аналізу однієї сторінки. Не залежить від БД, тому його можна
 * передати між вузлами (серіалізується в JSON).
 */
public record PageResult(String url, boolean ok, int statusCode, String title, int sizeBytes, int removed,
                         String cleanHtml, List<ParsedLink> links, Map<String, String> metadata,
                         List<TermHit> matches, String node) {

    public static PageResult failed(String url, int statusCode, String node) {
        return new PageResult(url, false, statusCode, "", 0, 0, "", List.of(), Map.of(), List.of(), node);
    }
}
