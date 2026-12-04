package kpi.crawler.service.export;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import kpi.crawler.model.CrawlTask;
import kpi.crawler.model.Page;
import kpi.crawler.model.TermMatch;
import kpi.crawler.repository.MatchWithUrl;
import kpi.crawler.repository.UnitOfWork;

/*
 Лабораторна робота №7 — шаблон «Template Method» (Шаблонний метод).
 
 export() — шаблонний метод: фіксує незмінний алгоритм експорту
 (зібрати дані → почати документ → заголовок → блок для кожної сторінки → підсумок → записати файл).
 Кроки, що залежать від формату, — абстрактні методи, які реалізують нащадки
 HtmlReportExporter, CsvReportExporter, JsonReportExporter.
 */
public abstract class ReportExporter {
    protected final UnitOfWork uow;
    private final Path outDir;

    protected ReportExporter(UnitOfWork uow, String outDir) {
        this.uow = uow;
        this.outDir = Path.of(outDir);
    }

    // ---------- шаблонний метод: послідовність кроків незмінна (final) ----------
    public final Path export(long taskId) {
        CrawlTask task = uow.tasks.getById(taskId)
                .orElseThrow(() -> new NoSuchElementException("Завдання " + taskId + " не знайдено"));
        List<PageReport> pages = collect(taskId);          // спільний крок
        begin(task);
        writeHeader(task, pages);
        for (PageReport report : pages) {
            if (include(report)) {                         // hook: нащадок може фільтрувати сторінки
                writePage(report);
            }
        }
        writeFooter(task, pages);
        return save(task, result());                       // спільний крок
    }

    // ---------- спільні кроки, реалізовані в базовому класі ----------
    private List<PageReport> collect(long taskId) {
        Map<Long, List<TermMatch>> byPage = new HashMap<>();
        for (MatchWithUrl m : uow.matches.getByTask(taskId)) {
            byPage.computeIfAbsent(m.getMatch().getPageId(), k -> new ArrayList<>()).add(m.getMatch());
        }
        List<PageReport> pages = new ArrayList<>();
        for (Page p : uow.pages.getByTask(taskId)) {
            pages.add(new PageReport(p, byPage.getOrDefault(p.getId(), List.of())));
        }
        return pages;
    }

    private Path save(CrawlTask task, String content) {
        try {
            Path folder = outDir.resolve("task_" + task.getId());
            Files.createDirectories(folder);
            Path path = folder.resolve("report." + extension());
            Files.writeString(path, content, StandardCharsets.UTF_8);
            return path;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    protected static int totalMatches(List<PageReport> pages) {
        return pages.stream().mapToInt(r -> r.matches().size()).sum();
    }

    // ---------- hook з типовою поведінкою ----------
    protected boolean include(PageReport report) {
        return true;
    }

    // ---------- примітивні операції, що залежать від формату ----------
    public abstract String extension();

    public abstract String mimeType();

    protected abstract void begin(CrawlTask task);

    protected abstract void writeHeader(CrawlTask task, List<PageReport> pages);

    protected abstract void writePage(PageReport report);

    protected abstract void writeFooter(CrawlTask task, List<PageReport> pages);

    protected abstract String result();
}
