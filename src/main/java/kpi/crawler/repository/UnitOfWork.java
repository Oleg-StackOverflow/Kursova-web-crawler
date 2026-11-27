package kpi.crawler.repository;

import kpi.crawler.db.Database;

/** Точка доступу до всіх репозиторіїв поверх одного з'єднання з БД. */
public class UnitOfWork {
    private final Database db;
    public final SiteRepository sites;
    public final CrawlTaskRepository tasks;
    public final PageRepository pages;
    public final PageMetadataRepository metadata;
    public final LinkRepository links;
    public final TermMatchRepository matches;

    public UnitOfWork(Database db) {
        this.db = db;
        this.sites = new SiteRepository(db);
        this.tasks = new CrawlTaskRepository(db);
        this.pages = new PageRepository(db);
        this.metadata = new PageMetadataRepository(db);
        this.links = new LinkRepository(db);
        this.matches = new TermMatchRepository(db);
    }

    public Database db() {
        return db;
    }
}
