package kpi.crawler.p2p;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;

/*
 Кожен вузол — водночас клієнт (PeerClient) і сервер (P2pApiController).
 Центрального сервера немає: вузол приєднується до будь-якого відомого вузла,
 отримує від нього список учасників (обмін списками пірів) і далі спілкується з ними напряму.
 */
public class P2PNode {
    private static final Logger LOG = Logger.getLogger(P2PNode.class.getName());

    private final String nodeId;
    private final String address;
    private final PeerRegistry registry;
    private final PeerClient client;

    public P2PNode(String nodeId, String address, PeerRegistry registry, PeerClient client) {
        this.nodeId = nodeId == null || nodeId.isBlank()
                ? "node-" + UUID.randomUUID().toString().substring(0, 6) : nodeId;
        this.address = PeerRegistry.stripSlash(address);
        this.registry = registry;
        this.client = client;
    }

    // ---------- серверна сторона рукостискання ----------
    public Map<String, Object> acceptHello(String otherId, String otherAddress) {
        if (!nodeId.equals(otherId)) {
            registry.upsert(otherId, otherAddress);
        }
        List<Map<String, String>> peers = new ArrayList<>();
        for (PeerInfo p : registry.alive()) {
            if (!p.getNodeId().equals(otherId)) {
                peers.add(Map.of("node_id", p.getNodeId(), "address", p.getAddress()));
            }
        }
        Map<String, Object> answer = new LinkedHashMap<>();
        answer.put("node_id", nodeId);
        answer.put("address", address);
        answer.put("peers", peers);
        return answer;
    }

    // ---------- клієнтська сторона: приєднання через будь-який відомий вузол ----------
    public List<PeerInfo> join(String seedAddress) {
        Deque<String> toVisit = new ArrayDeque<>();
        Set<String> seen = new HashSet<>();
        toVisit.push(PeerRegistry.stripSlash(seedAddress.trim()));
        seen.add(address);
        while (!toVisit.isEmpty()) {                       // обмін списками пірів (peer exchange)
            String addr = toVisit.pop();
            if (!seen.add(addr)) {
                continue;
            }
            try {
                PeerClient.HelloAnswer answer = client.hello(addr, nodeId, address);
                if (answer.nodeId().equals(nodeId)) {
                    continue;                              // це ми самі
                }
                registry.upsert(answer.nodeId(), answer.address());
                for (String peer : answer.peerAddresses()) {
                    if (!seen.contains(peer)) {
                        toVisit.push(peer);
                    }
                }
            } catch (PeerUnavailableException e) {
                LOG.warning("Вузол недоступний: " + e.getMessage());
            }
        }
        return registry.alive();
    }

    // Перевірити, які піри ще в мережі.
    public void refresh() {
        for (PeerInfo peer : registry.all()) {
            try {
                client.hello(peer.getAddress(), nodeId, address);
                registry.mark(peer.getNodeId(), true);
            } catch (PeerUnavailableException e) {
                registry.mark(peer.getNodeId(), false);
            }
        }
    }

    public String getNodeId() { return nodeId; }
    public String getAddress() { return address; }
    public PeerRegistry getRegistry() { return registry; }
    public PeerClient getClient() { return client; }
}
