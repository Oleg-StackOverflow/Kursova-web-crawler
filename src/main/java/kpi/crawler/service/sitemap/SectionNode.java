package kpi.crawler.service.sitemap;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Composite — розділ сайту з дочірніми розділами та сторінками.
public class SectionNode extends SiteComponent {
    private final Map<String, SiteComponent> children = new LinkedHashMap<>();

    public SectionNode(String name) {
        super(name);
    }

    @Override
    public boolean isComposite() {
        return true;
    }

    // ---------- керування дочірніми елементами ----------
    public SiteComponent add(SiteComponent child) {
        child.setParent(this);
        children.put(child.getName(), child);
        return child;
    }

    public void remove(String name) {
        SiteComponent removed = children.remove(name);
        if (removed != null) {
            removed.setParent(null);
        }
    }

    public SiteComponent child(String name) {
        return children.get(name);
    }

    // Спочатку розділи, потім сторінки, кожні за абеткою.
    public List<SiteComponent> getChildren() {
        List<SiteComponent> list = new ArrayList<>(children.values());
        list.sort(Comparator.comparing((SiteComponent c) -> !c.isComposite()).thenComparing(SiteComponent::getName));
        return list;
    }

    // ---------- операції Component: рекурсивне делегування дітям ----------
    @Override
    public int pageCount() {
        return children.values().stream().mapToInt(SiteComponent::pageCount).sum();
    }

    @Override
    public int matchCount() {
        return children.values().stream().mapToInt(SiteComponent::matchCount).sum();
    }

    @Override
    public long totalSize() {
        return children.values().stream().mapToLong(SiteComponent::totalSize).sum();
    }

    @Override
    protected void walk(int level, List<SiteMapRow> rows) {
        super.walk(level, rows);
        for (SiteComponent c : getChildren()) {
            c.walk(level + 1, rows);
        }
    }
}
