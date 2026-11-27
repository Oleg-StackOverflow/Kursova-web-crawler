package kpi.crawler.service.parse;

import java.util.List;
import java.util.Map;

/** Розпізнана структура сторінки після очищення. */
public record ParsedPage(String title, String text, String cleanHtml, List<ParsedLink> links,
                         Map<String, String> metadata, int removed) {
}
