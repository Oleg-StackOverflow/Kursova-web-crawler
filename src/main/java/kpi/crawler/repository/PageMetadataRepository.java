package kpi.crawler.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import kpi.crawler.db.Database;
import kpi.crawler.model.PageMetadata;

public class PageMetadataRepository extends JdbcRepository<PageMetadata> {
    public PageMetadataRepository(Database db) {
        super(db);
    }

    @Override
    protected String table() {
        return "page_metadata";
    }

    @Override
    protected List<String> columns() {
        return List.of("page_id", "name", "value");
    }

    @Override
    protected Object[] values(PageMetadata m) {
        return new Object[]{m.getPageId(), m.getName(), m.getValue()};
    }

    @Override
    protected PageMetadata map(ResultSet rs) throws SQLException {
        PageMetadata m = new PageMetadata(rs.getLong("page_id"), rs.getString("name"), rs.getString("value"));
        m.setId(rs.getLong("id"));
        return m;
    }

    @Override
    protected Long idOf(PageMetadata m) {
        return m.getId();
    }

    @Override
    protected void assignId(PageMetadata m, long id) {
        m.setId(id);
    }

    public List<PageMetadata> getByPage(long pageId) {
        return findBy("page_id", pageId);
    }
}
