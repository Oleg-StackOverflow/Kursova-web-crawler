package kpi.crawler.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import kpi.crawler.db.Database;
import kpi.crawler.p2p.P2PDispatcher;
import kpi.crawler.p2p.P2PNode;
import kpi.crawler.p2p.PeerClient;
import kpi.crawler.p2p.PeerRegistry;
import kpi.crawler.repository.UnitOfWork;
import kpi.crawler.service.CrawlerService;
import kpi.crawler.service.PageAnalyser;
import kpi.crawler.service.fetch.HttpPageFetcher;
import kpi.crawler.service.fetch.PageFetcher;
import kpi.crawler.service.fetch.PageFetcherProxy;
import kpi.crawler.service.parse.PageParser;
import kpi.crawler.service.parse.TermFinder;
import kpi.crawler.service.storage.HtmlStorage;

// Складання об'єктів системи (параметри беруться з application.properties / змінних середовища).
@Configuration
public class CrawlerConfig {

    @Bean(destroyMethod = "close")
    public Database database(@Value("${crawler.db-path}") String dbPath) {
        Database db = new Database(dbPath);
        db.initSchema();
        return db;
    }

    @Bean
    public UnitOfWork unitOfWork(Database db) {
        return new UnitOfWork(db);
    }

    // Клієнт отримує Proxy, але працює з ним через інтерфейс PageFetcher (лаб. 4).
    @Bean
    public PageFetcherProxy pageFetcher(@Value("${crawler.delay-ms}") long delayMs) {
        return new PageFetcherProxy(new HttpPageFetcher(), delayMs);
    }

    @Bean
    public PageAnalyser pageAnalyser(PageFetcher fetcher) {
        return new PageAnalyser(fetcher, new PageParser(), new TermFinder());
    }

    @Bean
    public HtmlStorage htmlStorage(@Value("${crawler.output-dir}") String outputDir) {
        return new HtmlStorage(outputDir);
    }

    // ---------- вузол P2P-мережі ----------
    @Bean
    public P2PNode p2pNode(Database db, PageAnalyser analyser,
                           @Value("${crawler.node-id}") String nodeId,
                           @Value("${crawler.node-address}") String address,
                           @Value("${crawler.p2p-token}") String token) {
        P2PNode node = new P2PNode(nodeId, address, new PeerRegistry(db), new PeerClient(token));
        analyser.setNodeId(node.getNodeId());          // у результатах видно, який вузол аналізував сторінку
        return node;
    }

    @Bean
    public CrawlerService crawlerService(UnitOfWork uow, PageAnalyser analyser, HtmlStorage storage, P2PNode node) {
        CrawlerService service = new CrawlerService(uow, analyser, storage);
        service.setP2pDispatcher(new P2PDispatcher(node, analyser, 2));
        return service;
    }

    // Після запуску приєднатися до мережі через вузол P2P_SEED (якщо задано).
    @Bean
    public ApplicationRunner joinNetwork(P2PNode node, @Value("${crawler.p2p-seed}") String seed) {
        return args -> {
            if (!seed.isBlank()) {
                node.join(seed);
            }
        };
    }
}
