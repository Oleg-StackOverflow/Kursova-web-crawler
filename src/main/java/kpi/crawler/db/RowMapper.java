package kpi.crawler.db;

import java.sql.ResultSet;
import java.sql.SQLException;

/** Перетворення поточного рядка результату запиту на об'єкт. */
@FunctionalInterface
public interface RowMapper<T> {
    T map(ResultSet rs) throws SQLException;
}
