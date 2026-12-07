package kpi.crawler.p2p;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import kpi.crawler.service.PageResult;

// Клієнтська частина вузла: виклики HTTP/JSON API інших вузлів.
public class PeerClient {
    public static final String TOKEN_HEADER = "X-P2P-Token";
    private static final ObjectMapper JSON = new ObjectMapper();

    private final String token;
    private final HttpClient http;
    private final Duration timeout;

    public PeerClient(String token) {
        this(token, Duration.ofSeconds(30));
    }

    public PeerClient(String token, Duration timeout) {
        this.token = token;
        this.timeout = timeout;
        this.http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(5)).build();
    }

    private JsonNode post(String address, String path, Object payload) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(PeerRegistry.stripSlash(address) + path))
                    .timeout(timeout)
                    .header("Content-Type", "application/json")
                    .header(TOKEN_HEADER, token)
                    .POST(HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(payload), StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> resp = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resp.statusCode() != 200) {
                throw new PeerUnavailableException(address + ": HTTP " + resp.statusCode());
            }
            return JSON.readTree(resp.body());
        } catch (IOException | IllegalArgumentException e) {
            throw new PeerUnavailableException(address + ": " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new PeerUnavailableException(address + ": перервано", e);
        }
    }

    // Рукостискання: повідомити про себе й отримати ідентифікатор вузла та список його пірів.
    public HelloAnswer hello(String address, String myId, String myAddress) {
        Map<String, String> me = new LinkedHashMap<>();
        me.put("node_id", myId);
        me.put("address", myAddress);
        JsonNode answer = post(address, "/p2p/hello", me);
        List<String> peers = new ArrayList<>();
        for (JsonNode p : answer.path("peers")) {
            peers.add(p.path("address").asText());
        }
        return new HelloAnswer(answer.path("node_id").asText(), answer.path("address").asText(), peers);
    }

    // Попросити вузол проаналізувати сторінки і повернути результати.
    public List<PageResult> analyse(String address, List<String> urls, String term) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("urls", urls);
        payload.put("term", term);
        JsonNode answer = post(address, "/p2p/analyse", payload);
        List<PageResult> results = new ArrayList<>();
        try {
            for (JsonNode r : answer.path("results")) {
                results.add(JSON.treeToValue(r, PageResult.class));
            }
        } catch (IOException e) {
            throw new PeerUnavailableException(address + ": некоректна відповідь", e);
        }
        return results;
    }

    // Відповідь на рукостискання.
    public record HelloAnswer(String nodeId, String address, List<String> peerAddresses) {
    }
}
