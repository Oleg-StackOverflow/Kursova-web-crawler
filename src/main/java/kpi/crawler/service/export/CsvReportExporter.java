package kpi.crawler.service.export;

import java.util.List;

import kpi.crawler.model.CrawlTask;
import kpi.crawler.model.Page;
import kpi.crawler.model.TermMatch;
import kpi.crawler.repository.UnitOfWork;

// CSV: один рядок на входження терміну; сторінки без входжень пропускаються (hook include).
public class CsvReportExporter extends ReportExporter {
    private StringBuilder out;

    public CsvReportExporter(UnitOfWork uow, String outDir) {
        super(uow, outDir);
    }

    @Override
    public String extension() {
        return "csv";
    }

    @Override
    public String mimeType() {
        return "text/csv";
    }

    @Override
    protected void begin(CrawlTask task) {
        out = new StringBuilder("﻿");        // BOM, щоб Excel правильно відкрив кирилицю
    }

    @Override
    protected void writeHeader(CrawlTask task, List<PageReport> pages) {
        row("url", "title", "depth", "position", "snippet");
    }

    @Override
    protected boolean include(PageReport report) {
        return !report.matches().isEmpty();
    }

    @Override
    protected void writePage(PageReport report) {
        Page p = report.page();
        for (TermMatch m : report.matches()) {
            row(p.getUrl(), p.getTitle(), String.valueOf(p.getDepth()), String.valueOf(m.getPosition()), m.getSnippet());
        }
    }

    @Override
    protected void writeFooter(CrawlTask task, List<PageReport> pages) {
        // у CSV підсумок не потрібен
    }

    @Override
    protected String result() {
        return out.toString();
    }

    private void row(String... cells) {
        for (int i = 0; i < cells.length; i++) {
            if (i > 0) {
                out.append(';');
            }
            String c = cells[i] == null ? "" : cells[i];
            if (c.contains(";") || c.contains("\"") || c.contains("\n")) {
                c = "\"" + c.replace("\"", "\"\"") + "\"";
            }
            out.append(c);
        }
        out.append("\r\n");
    }
}
