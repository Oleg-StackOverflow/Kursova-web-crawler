package kpi.crawler.p2p;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import kpi.crawler.db.Database;
import kpi.crawler.model.Times;

// Реєстр відомих вузлів мережі (таблиця peers).
public class PeerRegistry {
    private final Database db;

    public PeerRegistry(Database db) {
        this.db = db;
    }

    public void upsert(String nodeId, String address) {
        db.update("INSERT INTO peers (node_id, address, alive, last_seen, pages_done) VALUES (?, ?, 1, ?, 0) "
                + "ON CONFLICT(node_id) DO UPDATE SET address = excluded.address, alive = 1, "
                + "last_seen = excluded.last_seen", nodeId, stripSlash(address), Times.nowIso());
    }

    public Optional<PeerInfo> get(String nodeId) {
        return db.query("SELECT * FROM peers WHERE node_id = ?", PeerRegistry::toPeer, nodeId).stream().findFirst();
    }

    public List<PeerInfo> all() {
        return db.query("SELECT * FROM peers ORDER BY address", PeerRegistry::toPeer);
    }

    public List<PeerInfo> alive() {
        return db.query("SELECT * FROM peers WHERE alive = 1 ORDER BY address", PeerRegistry::toPeer);
    }

    public void mark(String nodeId, boolean alive) {
        if (alive) {
            db.update("UPDATE peers SET alive = 1, last_seen = ? WHERE node_id = ?", Times.nowIso(), nodeId);
        } else {
            db.update("UPDATE peers SET alive = 0 WHERE node_id = ?", nodeId);
        }
    }

    public void addWork(String nodeId, int pages) {
        db.update("UPDATE peers SET pages_done = pages_done + ? WHERE node_id = ?", pages, nodeId);
    }

    static String stripSlash(String address) {
        return address.endsWith("/") ? address.substring(0, address.length() - 1) : address;
    }

    private static PeerInfo toPeer(ResultSet rs) throws SQLException {
        return new PeerInfo(rs.getString("node_id"), rs.getString("address"), rs.getInt("alive") != 0,
                rs.getString("last_seen"), rs.getInt("pages_done"));
    }
}
