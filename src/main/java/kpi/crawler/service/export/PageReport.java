package kpi.crawler.service.export;

import java.util.List;

import kpi.crawler.model.Page;
import kpi.crawler.model.TermMatch;

// Сторінка разом із знайденими на ній входженнями терміну.
public record PageReport(Page page, List<TermMatch> matches) {
}
