package kpi.crawler.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import kpi.crawler.db.Database;

/**
 * Узагальнена реалізація репозиторію для SQLite: відображає сутність на таблицю.
 * Нащадки задають лише назву таблиці, колонки та перетворення рядок ↔ об'єкт.
 */
public abstract class JdbcRepository<T> implements Repository<T> {
    protected final Database db;

    protected JdbcRepository(Database db) {
        this.db = db;
    }

    protected abstract String table();

    /** Колонки таблиці без id, у порядку, який повертає values(). */
    protected abstract List<String> columns();

    protected abstract Object[] values(T entity);

    protected abstract T map(ResultSet rs) throws SQLException;

    protected abstract Long idOf(T entity);

    protected abstract void assignId(T entity, long id);

    @Override
    public T add(T entity) {
        String cols = String.join(", ", columns());
        String marks = columns().stream().map(c -> "?").collect(Collectors.joining(", "));
        long id = db.insert("INSERT INTO " + table() + " (" + cols + ") VALUES (" + marks + ")",
                values(entity));
        assignId(entity, id);
        return entity;
    }

    @Override
    public Optional<T> getById(long id) {
        List<T> rows = db.query("SELECT * FROM " + table() + " WHERE id = ?", this::map, id);
        return rows.stream().findFirst();
    }

    @Override
    public List<T> getAll() {
        return db.query("SELECT * FROM " + table() + " ORDER BY id", this::map);
    }

    @Override
    public void update(T entity) {
        String sets = columns().stream().map(c -> c + " = ?").collect(Collectors.joining(", "));
        Object[] values = values(entity);
        Object[] params = Arrays.copyOf(values, values.length + 1);
        params[values.length] = idOf(entity);
        db.update("UPDATE " + table() + " SET " + sets + " WHERE id = ?", params);
    }

    @Override
    public void delete(long id) {
        db.update("DELETE FROM " + table() + " WHERE id = ?", id);
    }

    /** Пошук за значенням однієї колонки. */
    protected List<T> findBy(String column, Object value) {
        return db.query("SELECT * FROM " + table() + " WHERE " + column + " = ? ORDER BY id",
                this::map, value);
    }
}
