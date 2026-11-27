package kpi.crawler.model;

/** Завдання на сканування: стартова адреса, шуканий термін, обмеження. */
public class CrawlTask {
    private Long id;
    private String startUrl;
    private String searchTerm;
    private int maxDepth = 2;
    private int maxPages = 20;
    private TaskStatus status = TaskStatus.NEW;
    private String createdAt = Times.nowIso();
    private String finishedAt;
    private String outputDir;

    public CrawlTask() {
    }

    public CrawlTask(String startUrl, String searchTerm, int maxDepth, int maxPages) {
        this.startUrl = startUrl;
        this.searchTerm = searchTerm;
        this.maxDepth = maxDepth;
        this.maxPages = maxPages;
    }

    public void start() {
        status = TaskStatus.RUNNING;
    }

    public void pause() {
        status = TaskStatus.PAUSED;
    }

    /** Чи можна продовжити сканування (після паузи або збою). */
    public boolean canResume() {
        return status == TaskStatus.PAUSED || status == TaskStatus.FAILED;
    }

    public void finish(boolean ok) {
        status = ok ? TaskStatus.DONE : TaskStatus.FAILED;
        finishedAt = Times.nowIso();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStartUrl() { return startUrl; }
    public void setStartUrl(String startUrl) { this.startUrl = startUrl; }
    public String getSearchTerm() { return searchTerm; }
    public void setSearchTerm(String searchTerm) { this.searchTerm = searchTerm; }
    public int getMaxDepth() { return maxDepth; }
    public void setMaxDepth(int maxDepth) { this.maxDepth = maxDepth; }
    public int getMaxPages() { return maxPages; }
    public void setMaxPages(int maxPages) { this.maxPages = maxPages; }
    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getFinishedAt() { return finishedAt; }
    public void setFinishedAt(String finishedAt) { this.finishedAt = finishedAt; }
    public String getOutputDir() { return outputDir; }
    public void setOutputDir(String outputDir) { this.outputDir = outputDir; }
}
