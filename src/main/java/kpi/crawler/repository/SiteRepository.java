package kpi.crawler.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import kpi.crawler.db.Database;
import kpi.crawler.model.Site;

public class SiteRepository extends JdbcRepository<Site> {
    public SiteRepository(Database db) {
        super(db);
    }

    @Override
    protected String table() {
        return "sites";
    }

    @Override
    protected List<String> columns() {
        return List.of("domain", "base_url", "first_visit", "last_visit", "visits_count", "pages_count");
    }

    @Override
    protected Object[] values(Site s) {
        return new Object[]{s.getDomain(), s.getBaseUrl(), s.getFirstVisit(), s.getLastVisit(),
                s.getVisitsCount(), s.getPagesCount()};
    }

    @Override
    protected Site map(ResultSet rs) throws SQLException {
        Site s = new Site(rs.getString("domain"), rs.getString("base_url"));
        s.setId(rs.getLong("id"));
        s.setFirstVisit(rs.getString("first_visit"));
        s.setLastVisit(rs.getString("last_visit"));
        s.setVisitsCount(rs.getInt("visits_count"));
        s.setPagesCount(rs.getInt("pages_count"));
        return s;
    }

    @Override
    protected Long idOf(Site s) {
        return s.getId();
    }

    @Override
    protected void assignId(Site s, long id) {
        s.setId(id);
    }

    public Optional<Site> getByDomain(String domain) {
        return findBy("domain", domain).stream().findFirst();
    }

    public List<Site> topVisited(int limit) {
        return db.query("SELECT * FROM sites ORDER BY visits_count DESC, pages_count DESC LIMIT ?",
                this::map, limit);
    }
}
