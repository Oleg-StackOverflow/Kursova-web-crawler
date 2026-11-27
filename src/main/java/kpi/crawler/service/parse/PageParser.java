package kpi.crawler.service.parse;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import kpi.crawler.util.Urls;

/** Розпізнає структуру сторінки: заголовок, метадані, посилання, текст. */
public class PageParser {
    private final ContentCleaner cleaner;

    public PageParser() {
        this(new ContentCleaner());
    }

    public PageParser(ContentCleaner cleaner) {
        this.cleaner = cleaner;
    }

    public ParsedPage parse(String html, String baseUrl) {
        Document doc = Jsoup.parse(html, baseUrl);
        Map<String, String> meta = metadata(doc);
        int removed = cleaner.clean(doc);
        String title = doc.title().trim();
        Element body = doc.body();
        List<ParsedLink> links = links(body, baseUrl);
        meta.put("links_count", String.valueOf(links.size()));
        meta.put("headings", String.valueOf(body.select("h1, h2, h3").size()));
        String text = body.text().replaceAll("\\s+", " ").trim();
        return new ParsedPage(title, text, body.outerHtml(), links, meta, removed);
    }

    private static Map<String, String> metadata(Document doc) {
        Map<String, String> meta = new LinkedHashMap<>();
        Element html = doc.selectFirst("html");
        if (html != null && !html.attr("lang").isEmpty()) {
            meta.put("lang", html.attr("lang"));
        }
        for (Element m : doc.select("meta[content]")) {
            String name = m.hasAttr("name") ? m.attr("name") : m.attr("property");
            if (!name.isEmpty() && !m.attr("content").isEmpty()) {
                meta.put(name.toLowerCase(Locale.ROOT), m.attr("content"));
            }
        }
        return meta;
    }

    private static List<ParsedLink> links(Element body, String baseUrl) {
        String host = Urls.netloc(baseUrl);
        Set<String> seen = new LinkedHashSet<>();
        List<ParsedLink> result = new ArrayList<>();
        for (Element a : body.select("a[href]")) {
            String href = a.attr("href").trim();
            if (href.startsWith("mailto:") || href.startsWith("javascript:") || href.startsWith("tel:")
                    || href.startsWith("#")) {
                continue;
            }
            String url = Urls.withoutFragment(a.absUrl("href"));
            if (!Urls.isHttp(url) || !seen.add(url)) {
                continue;
            }
            result.add(new ParsedLink(url, a.text().trim(), Urls.netloc(url).equals(host)));
        }
        return result;
    }
}
