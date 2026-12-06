package kpi.crawler.service.sitemap;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* 
 SiteComponent  — Component: спільний інтерфейс для розділу сайту і сторінки;
 PageLeaf       — Leaf: окрема відвідана сторінка;
 SectionNode    — Composite: розділ сайту (каталог шляху URL) з підрозділами та сторінками;
                  операції рекурсивно делегує дітям;
 SiteMapBuilder — будує дерево з плоского списку сторінок завдання.
 Клієнт (форма результатів) працює з деревом однаково, не розрізняючи розділи і сторінки.
 */
public abstract class SiteComponent {
    private final String name;
    private SectionNode parent;

    protected SiteComponent(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public SectionNode getParent() {
        return parent;
    }

    void setParent(SectionNode parent) {
        this.parent = parent;
    }

    public boolean isComposite() {
        return false;
    }

    public abstract int pageCount();

    public abstract int matchCount();

    public abstract long totalSize();

    // Обхід дерева в глибину: список (рівень вкладеності, вузол).
    public List<SiteMapRow> walk() {
        List<SiteMapRow> rows = new ArrayList<>();
        walk(0, rows);
        return rows;
    }

    protected void walk(int level, List<SiteMapRow> rows) {
        rows.add(new SiteMapRow(level, this));
    }

    // Шлях від кореня, напр. /patterns/proxy.html.
    public String path() {
        List<String> parts = new ArrayList<>();
        SiteComponent node = this;
        while (node != null && node.parent != null) {
            parts.add(node.name);
            node = node.parent;
        }
        Collections.reverse(parts);
        return "/" + String.join("/", parts);
    }
}
