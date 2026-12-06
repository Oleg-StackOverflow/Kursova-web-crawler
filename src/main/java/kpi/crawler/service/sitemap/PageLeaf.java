package kpi.crawler.service.sitemap;

import kpi.crawler.model.Page;

// Leaf — сторінка, не має дочірніх елементів.
public class PageLeaf extends SiteComponent {
    private final Page page;
    private final int matches;

    public PageLeaf(String name, Page page, int matches) {
        super(name);
        this.page = page;
        this.matches = matches;
    }

    public Page getPage() {
        return page;
    }

    @Override
    public int pageCount() {
        return 1;
    }

    @Override
    public int matchCount() {
        return matches;
    }

    @Override
    public long totalSize() {
        return page.getSizeBytes();
    }
}
