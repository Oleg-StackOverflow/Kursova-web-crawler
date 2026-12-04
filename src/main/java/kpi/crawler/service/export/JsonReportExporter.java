package kpi.crawler.service.export;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import kpi.crawler.model.CrawlTask;
import kpi.crawler.model.Page;
import kpi.crawler.model.TermMatch;
import kpi.crawler.repository.UnitOfWork;

// Звіт у форматі JSON.
public class JsonReportExporter extends ReportExporter {
    private static final ObjectMapper JSON = new ObjectMapper();
    private Map<String, Object> doc;
    private List<Map<String, Object>> pageList;

    public JsonReportExporter(UnitOfWork uow, String outDir) {
        super(uow, outDir);
    }

    @Override
    public String extension() {
        return "json";
    }

    @Override
    public String mimeType() {
        return "application/json";
    }

    @Override
    protected void begin(CrawlTask task) {
        doc = new LinkedHashMap<>();
        pageList = new ArrayList<>();
    }

    @Override
    protected void writeHeader(CrawlTask task, List<PageReport> pages) {
        Map<String, Object> t = new LinkedHashMap<>();
        t.put("id", task.getId());
        t.put("start_url", task.getStartUrl());
        t.put("term", task.getSearchTerm());
        t.put("max_depth", task.getMaxDepth());
        t.put("status", task.getStatus().name());
        doc.put("task", t);
        doc.put("pages", pageList);
    }

    @Override
    protected void writePage(PageReport report) {
        Page p = report.page();
        List<Map<String, Object>> matches = new ArrayList<>();
        for (TermMatch m : report.matches()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("position", m.getPosition());
            item.put("snippet", m.getSnippet());
            matches.add(item);
        }
        Map<String, Object> page = new LinkedHashMap<>();
        page.put("url", p.getUrl());
        page.put("title", p.getTitle());
        page.put("depth", p.getDepth());
        page.put("size", p.getSizeBytes());
        page.put("matches", matches);
        pageList.add(page);
    }

    @Override
    protected void writeFooter(CrawlTask task, List<PageReport> pages) {
        doc.put("total_matches", totalMatches(pages));
    }

    @Override
    protected String result() {
        try {
            return JSON.writerWithDefaultPrettyPrinter().writeValueAsString(doc);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }
}
