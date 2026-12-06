package kpi.crawler.service.sitemap;

// Рядок плоского подання дерева: рівень вкладеності і вузол.
public class SiteMapRow {
    private final int level;
    private final SiteComponent node;

    public SiteMapRow(int level, SiteComponent node) {
        this.level = level;
        this.node = node;
    }

    public int getLevel() { return level; }
    public SiteComponent getNode() { return node; }

    // Сторінка вузла-листка (для посилання у формі) або null для розділу.
    public kpi.crawler.model.Page getPage() {
        return node instanceof PageLeaf leaf ? leaf.getPage() : null;
    }

    public String getSizeKb() {
        return String.format(java.util.Locale.ROOT, "%.1f", node.totalSize() / 1024.0);
    }
}
