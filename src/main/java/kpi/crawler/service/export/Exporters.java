package kpi.crawler.service.export;

import java.util.Optional;

import kpi.crawler.repository.UnitOfWork;

// Вибір експортера за форматом (html, csv, json).
public final class Exporters {
    private Exporters() {
    }

    public static Optional<ReportExporter> forFormat(String format, UnitOfWork uow, String outDir) {
        return switch (format) {
            case "html" -> Optional.of(new HtmlReportExporter(uow, outDir));
            case "csv" -> Optional.of(new CsvReportExporter(uow, outDir));
            case "json" -> Optional.of(new JsonReportExporter(uow, outDir));
            default -> Optional.empty();
        };
    }
}
