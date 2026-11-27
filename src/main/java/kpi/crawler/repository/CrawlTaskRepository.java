package kpi.crawler.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import kpi.crawler.db.Database;
import kpi.crawler.model.CrawlTask;
import kpi.crawler.model.TaskStatus;

public class CrawlTaskRepository extends JdbcRepository<CrawlTask> {
    public CrawlTaskRepository(Database db) {
        super(db);
    }

    @Override
    protected String table() {
        return "crawl_tasks";
    }

    @Override
    protected List<String> columns() {
        return List.of("start_url", "search_term", "max_depth", "max_pages", "status",
                "created_at", "finished_at", "output_dir");
    }

    @Override
    protected Object[] values(CrawlTask t) {
        return new Object[]{t.getStartUrl(), t.getSearchTerm(), t.getMaxDepth(), t.getMaxPages(),
                t.getStatus(), t.getCreatedAt(), t.getFinishedAt(), t.getOutputDir()};
    }

    @Override
    protected CrawlTask map(ResultSet rs) throws SQLException {
        CrawlTask t = new CrawlTask(rs.getString("start_url"), rs.getString("search_term"),
                rs.getInt("max_depth"), rs.getInt("max_pages"));
        t.setId(rs.getLong("id"));
        t.setStatus(TaskStatus.valueOf(rs.getString("status")));
        t.setCreatedAt(rs.getString("created_at"));
        t.setFinishedAt(rs.getString("finished_at"));
        t.setOutputDir(rs.getString("output_dir"));
        return t;
    }

    @Override
    protected Long idOf(CrawlTask t) {
        return t.getId();
    }

    @Override
    protected void assignId(CrawlTask t, long id) {
        t.setId(id);
    }

    public List<CrawlTask> latest(int limit) {
        return db.query("SELECT * FROM crawl_tasks ORDER BY id DESC LIMIT ?", this::map, limit);
    }
}
