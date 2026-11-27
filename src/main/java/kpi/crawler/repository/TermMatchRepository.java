package kpi.crawler.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import kpi.crawler.db.Database;
import kpi.crawler.model.TermMatch;

public class TermMatchRepository extends JdbcRepository<TermMatch> {
    public TermMatchRepository(Database db) {
        super(db);
    }

    @Override
    protected String table() {
        return "term_matches";
    }

    @Override
    protected List<String> columns() {
        return List.of("page_id", "term", "snippet", "position");
    }

    @Override
    protected Object[] values(TermMatch m) {
        return new Object[]{m.getPageId(), m.getTerm(), m.getSnippet(), m.getPosition()};
    }

    @Override
    protected TermMatch map(ResultSet rs) throws SQLException {
        TermMatch m = new TermMatch(rs.getLong("page_id"), rs.getString("term"), rs.getString("snippet"),
                rs.getInt("position"));
        m.setId(rs.getLong("id"));
        return m;
    }

    @Override
    protected Long idOf(TermMatch m) {
        return m.getId();
    }

    @Override
    protected void assignId(TermMatch m, long id) {
        m.setId(id);
    }

    public List<MatchWithUrl> getByTask(long taskId) {
        return db.query("SELECT m.*, p.url AS page_url FROM term_matches m "
                        + "JOIN pages p ON p.id = m.page_id WHERE p.task_id = ? ORDER BY m.id",
                rs -> new MatchWithUrl(map(rs), rs.getString("page_url")), taskId);
    }

    public long countByTask(long taskId) {
        return db.queryLong("SELECT COUNT(*) FROM term_matches m JOIN pages p ON p.id = m.page_id "
                + "WHERE p.task_id = ?", taskId);
    }
}
