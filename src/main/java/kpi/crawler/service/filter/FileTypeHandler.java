package kpi.crawler.service.filter;

import java.util.regex.Pattern;

import kpi.crawler.util.Urls;

// Відхиляє файли, зображення, архіви — все, що не є HTML-документом.
public class FileTypeHandler extends LinkHandler {
    private static final Pattern BINARY = Pattern.compile(
            "\\.(pdf|jpe?g|png|gif|svg|webp|zip|rar|7z|exe|mp[34]|avi|docx?|xlsx?|pptx?|css|js)$",
            Pattern.CASE_INSENSITIVE);

    @Override
    protected boolean rejects(String url, CrawlContext ctx) {
        return BINARY.matcher(Urls.path(url)).find();
    }

    @Override
    protected String reason() {
        return "не HTML-документ (файл, зображення, архів)";
    }
}
