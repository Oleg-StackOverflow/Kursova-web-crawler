package kpi.crawler.repository;

import kpi.crawler.model.TermMatch;

/** Входження терміну разом з адресою сторінки, де його знайдено. */
public class MatchWithUrl {
    private final TermMatch match;
    private final String pageUrl;

    public MatchWithUrl(TermMatch match, String pageUrl) {
        this.match = match;
        this.pageUrl = pageUrl;
    }

    public TermMatch getMatch() { return match; }
    public String getPageUrl() { return pageUrl; }
}
