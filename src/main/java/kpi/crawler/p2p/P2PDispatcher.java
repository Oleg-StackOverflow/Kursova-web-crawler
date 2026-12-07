package kpi.crawler.p2p;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.logging.Logger;

import kpi.crawler.service.PageAnalyser;
import kpi.crawler.service.PageResult;

/*
 Ділить пакет адрес між собою і живими пірами та опитує їх паралельно.
 Якщо пір не відповів, його частину виконує локальний вузол, а сам пір
 позначається як недоступний — сканування не переривається.
 */
public class P2PDispatcher implements WorkDispatcher {
    private static final Logger LOG = Logger.getLogger(P2PDispatcher.class.getName());

    private final P2PNode node;
    private final PageAnalyser local;
    private final int perNode;

    public P2PDispatcher(P2PNode node, PageAnalyser local, int perNode) {
        this.node = node;
        this.local = local;
        this.perNode = perNode;
    }

    @Override
    public int capacity() {
        return (1 + node.getRegistry().alive().size()) * perNode;
    }

    @Override
    public List<PageResult> analyse(List<String> urls, String term) {
        List<PeerInfo> workers = new ArrayList<>();
        workers.add(null);                                       // null — цей вузол
        workers.addAll(node.getRegistry().alive());
        List<List<String>> parts = new ArrayList<>();
        for (int i = 0; i < workers.size(); i++) {
            parts.add(new ArrayList<>());
        }
        for (int i = 0; i < urls.size(); i++) {                  // рівномірний розподіл
            parts.get(i % workers.size()).add(urls.get(i));
        }

        ExecutorService pool = Executors.newFixedThreadPool(workers.size());
        try {
            List<Future<List<PageResult>>> futures = new ArrayList<>();
            for (int i = 0; i < workers.size(); i++) {
                PeerInfo peer = workers.get(i);
                List<String> part = parts.get(i);
                futures.add(pool.submit(() -> {
                    if (part.isEmpty()) {
                        return List.<PageResult>of();
                    }
                    if (peer == null) {
                        return analyseLocally(part, term);
                    }
                    try {
                        return node.getClient().analyse(peer.getAddress(), part, term);
                    } catch (PeerUnavailableException e) {
                        LOG.warning("Пір " + peer.getNodeId() + " вибув: " + e.getMessage());
                        return null;
                    }
                }));
            }
            Map<String, PageResult> results = new HashMap<>();
            for (int i = 0; i < workers.size(); i++) {
                PeerInfo peer = workers.get(i);
                List<PageResult> res = futures.get(i).get();
                if (res == null) {                               // відмова піра -> виконуємо локально
                    node.getRegistry().mark(peer.getNodeId(), false);
                    res = analyseLocally(parts.get(i), term);
                } else if (peer != null && !parts.get(i).isEmpty()) {
                    node.getRegistry().mark(peer.getNodeId(), true);
                    node.getRegistry().addWork(peer.getNodeId(), res.size());
                }
                for (PageResult r : res) {
                    results.put(r.url(), r);
                }
            }
            List<PageResult> ordered = new ArrayList<>();
            for (String url : urls) {
                if (results.containsKey(url)) {
                    ordered.add(results.get(url));
                }
            }
            return ordered;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Розподілене сканування перервано", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Помилка аналізу сторінок", e.getCause());
        } finally {
            pool.shutdown();
        }
    }

    private List<PageResult> analyseLocally(List<String> urls, String term) {
        List<PageResult> list = new ArrayList<>();
        for (String u : urls) {
            list.add(local.analyse(u, term));
        }
        return list;
    }
}
