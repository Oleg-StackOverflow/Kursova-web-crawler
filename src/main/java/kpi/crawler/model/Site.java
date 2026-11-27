package kpi.crawler.model;

/** Сайт (домен), який відвідував сканер; зберігає статистику відвідувань. */
public class Site {
    private Long id;
    private String domain;
    private String baseUrl;
    private String firstVisit = Times.nowIso();
    private String lastVisit = Times.nowIso();
    private int visitsCount;
    private int pagesCount;

    public Site() {
    }

    public Site(String domain, String baseUrl) {
        this.domain = domain;
        this.baseUrl = baseUrl;
    }

    /** Зареєструвати відвідування сайту. */
    public void registerVisit(int pages) {
        visitsCount++;
        pagesCount += pages;
        lastVisit = Times.nowIso();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }
    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public String getFirstVisit() { return firstVisit; }
    public void setFirstVisit(String firstVisit) { this.firstVisit = firstVisit; }
    public String getLastVisit() { return lastVisit; }
    public void setLastVisit(String lastVisit) { this.lastVisit = lastVisit; }
    public int getVisitsCount() { return visitsCount; }
    public void setVisitsCount(int visitsCount) { this.visitsCount = visitsCount; }
    public int getPagesCount() { return pagesCount; }
    public void setPagesCount(int pagesCount) { this.pagesCount = pagesCount; }
}
