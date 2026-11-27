package kpi.crawler.service.storage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

import kpi.crawler.service.parse.TermHit;
import kpi.crawler.util.Html;
import kpi.crawler.util.Urls;

/** Зберігає знайдені дані як набір HTML-файлів: output/task_N/домен/хеш.html + index.html. */
public class HtmlStorage {
    private final Path root;

    public HtmlStorage(String root) {
        this.root = Path.of(root);
    }

    public Path taskDir(long taskId) {
        Path dir = root.resolve("task_" + taskId);
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return dir;
    }

    public String savePage(long taskId, String url, String title, String cleanHtml, List<TermHit> matches) {
        Path folder = taskDir(taskId).resolve(Urls.netloc(url).replace(":", "_"));
        StringBuilder found = new StringBuilder();
        for (TermHit hit : matches) {
            found.append("<li>").append(Html.escape(hit.snippet())).append("</li>");
        }
        String doc = "<!DOCTYPE html><html><head><meta charset='utf-8'><title>" + Html.escape(title)
                + "</title><meta name='source' content='" + Html.escape(url) + "'></head><body>"
                + "<header><h1>" + Html.escape(title) + "</h1><p>Джерело: <a href='" + Html.escape(url) + "'>"
                + Html.escape(url) + "</a></p></header>"
                + "<section id='matches'><h2>Знайдені входження (" + matches.size() + ")</h2><ul>" + found
                + "</ul></section><section id='content'>" + cleanHtml + "</section></body></html>";
        Path path = folder.resolve(sha1(url).substring(0, 12) + ".html");
        write(path, doc);
        return path.toString();
    }

    public String writeIndex(long taskId, String term, List<SavedPage> pages) {
        Path dir = taskDir(taskId);
        StringBuilder rows = new StringBuilder();
        for (SavedPage p : pages) {
            String rel = dir.toAbsolutePath().relativize(Path.of(p.path()).toAbsolutePath())
                    .toString().replace('\\', '/');
            String title = p.title() == null || p.title().isEmpty() ? p.url() : p.title();
            rows.append("<tr><td><a href='").append(Html.escape(rel)).append("'>").append(Html.escape(title))
                    .append("</a></td><td>").append(Html.escape(p.url())).append("</td><td>")
                    .append(p.matches()).append("</td></tr>");
        }
        String doc = "<!DOCTYPE html><html><head><meta charset='utf-8'><title>Завдання " + taskId
                + "</title></head><body><h1>Результати пошуку «" + Html.escape(term) + "»</h1><table border='1'>"
                + "<tr><th>Сторінка</th><th>URL</th><th>Входжень</th></tr>" + rows + "</table></body></html>";
        Path path = dir.resolve("index.html");
        write(path, doc);
        return path.toString();
    }

    private static void write(Path path, String content) {
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, content, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String sha1(String s) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(s.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
