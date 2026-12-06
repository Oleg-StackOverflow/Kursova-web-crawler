package kpi.crawler.service.sitemap;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import kpi.crawler.model.Page;
import kpi.crawler.util.Urls;

// Будує дерево Composite з адрес сторінок: каталоги шляху стають розділами.
public class SiteMapBuilder {
    public SectionNode build(String host, List<Page> pages, Map<Long, Integer> matchesByPage) {
        SectionNode root = new SectionNode(host);
        for (Page page : pages) {
            List<String> segments = new ArrayList<>();
            for (String s : Urls.path(page.getUrl()).split("/")) {
                if (!s.isEmpty()) {
                    segments.add(s);
                }
            }
            if (segments.isEmpty()) {
                segments.add("index.html");
            }
            SectionNode node = root;
            for (String folder : segments.subList(0, segments.size() - 1)) {     // каталоги -> розділи
                SiteComponent existing = node.child(folder);
                if (existing instanceof SectionNode section) {
                    node = section;
                } else {
                    node = (SectionNode) node.add(new SectionNode(folder));
                }
            }
            String name = segments.get(segments.size() - 1);
            String query = Urls.query(page.getUrl());
            if (!query.isEmpty()) {
                name += "?" + query;
            }
            node.add(new PageLeaf(name, page, matchesByPage.getOrDefault(page.getId(), 0)));
        }
        return root;
    }
}
