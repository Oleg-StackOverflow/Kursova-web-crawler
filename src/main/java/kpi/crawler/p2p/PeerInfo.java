package kpi.crawler.p2p;

// Відомий вузол мережі.
public class PeerInfo {
    private final String nodeId;
    private final String address;          // базова адреса HTTP API вузла, напр. http://127.0.0.1:8081
    private final boolean alive;
    private final String lastSeen;
    private final int pagesDone;           // скільки сторінок цей вузол проаналізував для нас

    public PeerInfo(String nodeId, String address, boolean alive, String lastSeen, int pagesDone) {
        this.nodeId = nodeId;
        this.address = address;
        this.alive = alive;
        this.lastSeen = lastSeen;
        this.pagesDone = pagesDone;
    }

    public String getNodeId() { return nodeId; }
    public String getAddress() { return address; }
    public boolean isAlive() { return alive; }
    public String getLastSeen() { return lastSeen; }
    public int getPagesDone() { return pagesDone; }
}
