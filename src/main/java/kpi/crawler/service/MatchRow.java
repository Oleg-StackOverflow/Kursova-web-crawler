package kpi.crawler.service;

/** Рядок таблиці входжень для веб-форми: сторінка і фрагмент із виділеним терміном. */
public class MatchRow {
    private final String pageUrl;
    private final String snippetHtml;

    public MatchRow(String pageUrl, String snippetHtml) {
        this.pageUrl = pageUrl;
        this.snippetHtml = snippetHtml;
    }

    public String getPageUrl() { return pageUrl; }
    public String getSnippetHtml() { return snippetHtml; }
}
