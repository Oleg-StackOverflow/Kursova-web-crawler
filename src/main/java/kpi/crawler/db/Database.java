package kpi.crawler.db;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Підключення до бази даних SQLite, спільне для всіх репозиторіїв.
 * Веб-сервер обслуговує запити в кількох потоках, тому доступ до з'єднання
 * синхронізовано блокуванням.
 */
public class Database implements AutoCloseable {
    private final Connection connection;
    private final ReentrantLock lock = new ReentrantLock();

    public Database(String path) {
        try {
            if (!":memory:".equals(path)) {
                Path parent = Path.of(path).toAbsolutePath().getParent();
                if (parent != null) {
                    Files.createDirectories(parent);
                }
            }
            connection = DriverManager.getConnection("jdbc:sqlite:" + path);
            try (Statement st = connection.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON");
            }
        } catch (SQLException | IOException e) {
            throw new DatabaseException("Не вдалося відкрити БД " + path, e);
        }
    }

    /** Створити таблиці зі скрипту schema.sql (ресурс у classpath). */
    public void initSchema() {
        String script;
        try (InputStream in = Database.class.getResourceAsStream("/schema.sql")) {
            if (in == null) {
                throw new IllegalStateException("Не знайдено schema.sql");
            }
            script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DatabaseException("Не вдалося прочитати schema.sql", e);
        }
        StringBuilder clean = new StringBuilder();
        for (String line : script.split("\\R")) {
            int comment = line.indexOf("--");
            clean.append(comment >= 0 ? line.substring(0, comment) : line).append('\n');
        }
        lock.lock();
        try (Statement st = connection.createStatement()) {
            for (String sql : clean.toString().split(";")) {
                if (!sql.isBlank()) {
                    st.execute(sql);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Помилка створення схеми БД", e);
        } finally {
            lock.unlock();
        }
    }

    /** INSERT: повертає ідентифікатор доданого рядка. */
    public long insert(String sql, Object... params) {
        lock.lock();
        try {
            try (PreparedStatement ps = prepare(sql, params)) {
                ps.executeUpdate();
            }
            try (Statement st = connection.createStatement();
                 ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Помилка запиту: " + sql, e);
        } finally {
            lock.unlock();
        }
    }

    /** UPDATE / DELETE: повертає кількість змінених рядків. */
    public int update(String sql, Object... params) {
        lock.lock();
        try (PreparedStatement ps = prepare(sql, params)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Помилка запиту: " + sql, e);
        } finally {
            lock.unlock();
        }
    }

    /** SELECT: кожен рядок перетворюється на об'єкт за допомогою mapper. */
    public <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        lock.lock();
        try (PreparedStatement ps = prepare(sql, params);
             ResultSet rs = ps.executeQuery()) {
            List<T> result = new ArrayList<>();
            while (rs.next()) {
                result.add(mapper.map(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new DatabaseException("Помилка запиту: " + sql, e);
        } finally {
            lock.unlock();
        }
    }

    /** SELECT одного числа (COUNT, SUM...). */
    public long queryLong(String sql, Object... params) {
        List<Long> rows = query(sql, rs -> rs.getLong(1), params);
        return rows.isEmpty() ? 0L : rows.get(0);
    }

    private PreparedStatement prepare(String sql, Object... params) throws SQLException {
        PreparedStatement ps = connection.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            Object value = params[i];
            if (value instanceof Boolean b) {
                value = b ? 1 : 0;
            } else if (value instanceof Enum<?> e) {
                value = e.name();
            }
            ps.setObject(i + 1, value);
        }
        return ps;
    }

    @Override
    public void close() {
        try {
            connection.close();
        } catch (SQLException e) {
            throw new DatabaseException("Помилка закриття БД", e);
        }
    }
}
