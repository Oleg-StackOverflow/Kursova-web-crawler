package kpi.crawler.model;

/** Посилання, знайдене на сторінці. */
public class Link {
    private Long id;
    private long fromPageId;
    private String toUrl;
    private String anchorText = "";
    private boolean internal = true;

    public Link() {
    }

    public Link(long fromPageId, String toUrl, String anchorText, boolean internal) {
        this.fromPageId = fromPageId;
        this.toUrl = toUrl;
        this.anchorText = anchorText;
        this.internal = internal;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public long getFromPageId() { return fromPageId; }
    public void setFromPageId(long fromPageId) { this.fromPageId = fromPageId; }
    public String getToUrl() { return toUrl; }
    public void setToUrl(String toUrl) { this.toUrl = toUrl; }
    public String getAnchorText() { return anchorText; }
    public void setAnchorText(String anchorText) { this.anchorText = anchorText; }
    public boolean isInternal() { return internal; }
    public void setInternal(boolean internal) { this.internal = internal; }
}
