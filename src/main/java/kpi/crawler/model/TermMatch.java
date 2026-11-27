package kpi.crawler.model;

/** Знайдене входження шуканого терміну з контекстом (фрагментом тексту). */
public class TermMatch {
    private Long id;
    private long pageId;
    private String term;
    private String snippet;
    private int position;

    public TermMatch() {
    }

    public TermMatch(long pageId, String term, String snippet, int position) {
        this.pageId = pageId;
        this.term = term;
        this.snippet = snippet;
        this.position = position;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public long getPageId() { return pageId; }
    public void setPageId(long pageId) { this.pageId = pageId; }
    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }
    public String getSnippet() { return snippet; }
    public void setSnippet(String snippet) { this.snippet = snippet; }
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
}
