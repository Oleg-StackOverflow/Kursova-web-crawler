package kpi.crawler.service.memento;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import kpi.crawler.db.Database;

// Caretaker — історія знімків завдань у таблиці crawl_snapshots. Вміст знімків не аналізує
public class CrawlCaretaker {
    private final Database db;

    public CrawlCaretaker(Database db) {
        this.db = db;
    }

    public void push(CrawlMemento m) {
        db.insert("INSERT INTO crawl_snapshots (task_id, pages_done, queue_size, created_at, state) "
                + "VALUES (?, ?, ?, ?, ?)", m.getTaskId(), m.getPagesDone(), m.getQueueSize(), m.getCreatedAt(), m.state());
    }

    public Optional<CrawlMemento> last(long taskId) {
        return db.query("SELECT * FROM crawl_snapshots WHERE task_id = ? ORDER BY id DESC LIMIT 1",
                CrawlCaretaker::toMemento, taskId).stream().findFirst();
    }

    public List<CrawlMemento> history(long taskId) {
        return db.query("SELECT * FROM crawl_snapshots WHERE task_id = ? ORDER BY id", CrawlCaretaker::toMemento, taskId);
    }

    private static CrawlMemento toMemento(ResultSet rs) throws SQLException {
        return new CrawlMemento(rs.getLong("task_id"), rs.getInt("pages_done"), rs.getInt("queue_size"),
                rs.getString("created_at"), rs.getString("state"));
    }
}
