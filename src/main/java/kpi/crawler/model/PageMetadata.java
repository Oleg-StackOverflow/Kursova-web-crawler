package kpi.crawler.model;

/** Метадані сторінки (description, keywords, мова, кількість посилань...). */
public class PageMetadata {
    private Long id;
    private long pageId;
    private String name;
    private String value;

    public PageMetadata() {
    }

    public PageMetadata(long pageId, String name, String value) {
        this.pageId = pageId;
        this.name = name;
        this.value = value;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public long getPageId() { return pageId; }
    public void setPageId(long pageId) { this.pageId = pageId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
}
