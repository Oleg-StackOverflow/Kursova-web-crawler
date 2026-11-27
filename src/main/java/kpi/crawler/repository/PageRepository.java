package kpi.crawler.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import kpi.crawler.db.Database;
import kpi.crawler.model.Page;

public class PageRepository extends JdbcRepository<Page> {
    public PageRepository(Database db) {
        super(db);
    }

    @Override
    protected String table() {
        return "pages";
    }

    @Override
    protected List<String> columns() {
        return List.of("task_id", "site_id", "url", "title", "depth", "status_code", "size_bytes",
                "removed_elements", "saved_path", "fetched_at", "node");
    }

    @Override
    protected Object[] values(Page p) {
        return new Object[]{p.getTaskId(), p.getSiteId(), p.getUrl(), p.getTitle(), p.getDepth(),
                p.getStatusCode(), p.getSizeBytes(), p.getRemovedElements(), p.getSavedPath(),
                p.getFetchedAt(), p.getNode()};
    }

    @Override
    protected Page map(ResultSet rs) throws SQLException {
        Page p = new Page(rs.getLong("task_id"), rs.getLong("site_id"), rs.getString("url"),
                rs.getInt("depth"));
        p.setId(rs.getLong("id"));
        p.setTitle(rs.getString("title"));
        p.setStatusCode(rs.getInt("status_code"));
        p.setSizeBytes(rs.getInt("size_bytes"));
        p.setRemovedElements(rs.getInt("removed_elements"));
        p.setSavedPath(rs.getString("saved_path"));
        p.setFetchedAt(rs.getString("fetched_at"));
        p.setNode(rs.getString("node"));
        return p;
    }

    @Override
    protected Long idOf(Page p) {
        return p.getId();
    }

    @Override
    protected void assignId(Page p, long id) {
        p.setId(id);
    }

    public List<Page> getByTask(long taskId) {
        return findBy("task_id", taskId);
    }

    public long countByTask(long taskId) {
        return db.queryLong("SELECT COUNT(*) FROM pages WHERE task_id = ?", taskId);
    }

    public boolean exists(long taskId, String url) {
        return db.queryLong("SELECT COUNT(*) FROM pages WHERE task_id = ? AND url = ?", taskId, url) > 0;
    }
}
