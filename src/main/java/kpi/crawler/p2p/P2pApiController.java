package kpi.crawler.p2p;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import kpi.crawler.service.PageAnalyser;
import kpi.crawler.service.PageResult;

// Серверна частина вузла: HTTP/JSON API для інших вузлів мережі.
@RestController
@RequestMapping("/p2p")
public class P2pApiController {
    private static final int MAX_BATCH = 20;            // обмеження розміру пакета

    private final P2PNode node;
    private final PageAnalyser analyser;
    private final String token;

    public P2pApiController(P2PNode node, PageAnalyser analyser, @Value("${crawler.p2p-token}") String token) {
        this.node = node;
        this.analyser = analyser;
        this.token = token;
    }

    // Лише вузли зі спільним мережевим токеном можуть звертатися до API.
    private void checkToken(String given) {
        byte[] a = (given == null ? "" : given).getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(a, token.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Невірний мережевий токен");
        }
    }

    @PostMapping("/hello")
    public Map<String, Object> hello(@RequestHeader(value = PeerClient.TOKEN_HEADER, required = false) String tok,
                                     @RequestBody Map<String, Object> body) {
        checkToken(tok);
        return node.acceptHello(String.valueOf(body.get("node_id")), String.valueOf(body.get("address")));
    }

    @PostMapping("/analyse")
    public Map<String, Object> analyse(@RequestHeader(value = PeerClient.TOKEN_HEADER, required = false) String tok,
                                       @RequestBody Map<String, Object> body) {
        checkToken(tok);
        List<PageResult> results = new ArrayList<>();
        Object urls = body.get("urls");
        String term = String.valueOf(body.get("term"));
        if (urls instanceof List<?> list) {
            for (Object u : list.subList(0, Math.min(list.size(), MAX_BATCH))) {
                results.add(analyser.analyse(String.valueOf(u), term));
            }
        }
        Map<String, Object> answer = new LinkedHashMap<>();
        answer.put("node_id", node.getNodeId());
        answer.put("results", results);
        return answer;
    }
}
