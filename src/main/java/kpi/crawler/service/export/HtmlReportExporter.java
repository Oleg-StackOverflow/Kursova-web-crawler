package kpi.crawler.service.export;

import java.util.List;

import kpi.crawler.model.CrawlTask;
import kpi.crawler.model.Page;
import kpi.crawler.model.TermMatch;
import kpi.crawler.repository.UnitOfWork;
import kpi.crawler.util.Html;

// Звіт у вигляді HTML-сторінки.
public class HtmlReportExporter extends ReportExporter {
    private StringBuilder out;

    public HtmlReportExporter(UnitOfWork uow, String outDir) {
        super(uow, outDir);
    }

    @Override
    public String extension() {
        return "html";
    }

    @Override
    public String mimeType() {
        return "text/html";
    }

    @Override
    protected void begin(CrawlTask task) {
        out = new StringBuilder("<!DOCTYPE html><html lang='uk'><head><meta charset='utf-8'><title>Звіт: ")
                .append(Html.escape(task.getSearchTerm())).append("</title></head><body>");
    }

    @Override
    protected void writeHeader(CrawlTask task, List<PageReport> pages) {
        out.append("<h1>Пошук «").append(Html.escape(task.getSearchTerm())).append("»</h1>")
                .append("<p>Старт: ").append(Html.escape(task.getStartUrl())).append(" · глибина ")
                .append(task.getMaxDepth()).append(" · сторінок: ").append(pages.size()).append("</p>");
    }

    @Override
    protected void writePage(PageReport report) {
        Page p = report.page();
        String title = p.getTitle() == null || p.getTitle().isEmpty() ? p.getUrl() : p.getTitle();
        out.append("<section><h2>").append(Html.escape(title)).append("</h2><p><a href='")
                .append(Html.escape(p.getUrl())).append("'>").append(Html.escape(p.getUrl()))
                .append("</a> · глибина ").append(p.getDepth()).append("</p><ul>");
        for (TermMatch m : report.matches()) {
            out.append("<li>").append(Html.highlight(m.getSnippet(), m.getTerm())).append("</li>");
        }
        out.append("</ul></section>");
    }

    @Override
    protected void writeFooter(CrawlTask task, List<PageReport> pages) {
        out.append("<footer>Усього входжень: ").append(totalMatches(pages)).append("</footer></body></html>");
    }

    @Override
    protected String result() {
        return out.toString();
    }
}
