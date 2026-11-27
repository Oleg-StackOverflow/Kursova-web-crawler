package kpi.crawler.model;

/** Відвідана сторінка після очищення від несемантичних елементів. */
public class Page {
    private Long id;
    private long taskId;
    private long siteId;
    private String url;
    private String title = "";
    private int depth;
    private int statusCode = 200;
    private int sizeBytes;
    private int removedElements;
    private String savedPath;
    private String fetchedAt = Times.nowIso();
    private String node = "local";

    public Page() {
    }

    public Page(long taskId, long siteId, String url, int depth) {
        this.taskId = taskId;
        this.siteId = siteId;
        this.url = url;
        this.depth = depth;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public long getTaskId() { return taskId; }
    public void setTaskId(long taskId) { this.taskId = taskId; }
    public long getSiteId() { return siteId; }
    public void setSiteId(long siteId) { this.siteId = siteId; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public int getDepth() { return depth; }
    public void setDepth(int depth) { this.depth = depth; }
    public int getStatusCode() { return statusCode; }
    public void setStatusCode(int statusCode) { this.statusCode = statusCode; }
    public int getSizeBytes() { return sizeBytes; }
    public void setSizeBytes(int sizeBytes) { this.sizeBytes = sizeBytes; }
    public int getRemovedElements() { return removedElements; }
    public void setRemovedElements(int removedElements) { this.removedElements = removedElements; }
    public String getSavedPath() { return savedPath; }
    public void setSavedPath(String savedPath) { this.savedPath = savedPath; }
    public String getFetchedAt() { return fetchedAt; }
    public void setFetchedAt(String fetchedAt) { this.fetchedAt = fetchedAt; }
    public String getNode() { return node; }
    public void setNode(String node) { this.node = node; }
}
