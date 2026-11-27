package kpi.crawler.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import kpi.crawler.db.Database;
import kpi.crawler.model.Link;

public class LinkRepository extends JdbcRepository<Link> {
    public LinkRepository(Database db) {
        super(db);
    }

    @Override
    protected String table() {
        return "links";
    }

    @Override
    protected List<String> columns() {
        return List.of("from_page_id", "to_url", "anchor_text", "is_internal");
    }

    @Override
    protected Object[] values(Link l) {
        return new Object[]{l.getFromPageId(), l.getToUrl(), l.getAnchorText(), l.isInternal()};
    }

    @Override
    protected Link map(ResultSet rs) throws SQLException {
        Link l = new Link(rs.getLong("from_page_id"), rs.getString("to_url"), rs.getString("anchor_text"),
                rs.getInt("is_internal") != 0);
        l.setId(rs.getLong("id"));
        return l;
    }

    @Override
    protected Long idOf(Link l) {
        return l.getId();
    }

    @Override
    protected void assignId(Link l, long id) {
        l.setId(id);
    }

    public List<Link> getByPage(long pageId) {
        return findBy("from_page_id", pageId);
    }
}
