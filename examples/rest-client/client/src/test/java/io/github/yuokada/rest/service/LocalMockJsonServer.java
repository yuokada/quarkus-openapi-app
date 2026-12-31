package io.github.yuokada.rest.service;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class LocalMockJsonServer implements QuarkusTestResourceLifecycleManager {
    private HttpServer server;

    @Override
    public Map<String, String> start() {
        try {
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        server.createContext("/", this::handle);
        server.start();
        String url = "http://127.0.0.1:" + server.getAddress().getPort();
        return Map.of(
            "quarkus.rest-client.my-json-server.url", url,
            "quarkus.rest-client.bms-api.url", url);
    }

    @Override
    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private void handle(HttpExchange exchange) throws IOException {
        try {
            String json = switch (exchange.getRequestURI().getPath()) {
                case "/api/v1/teams" -> """
                    [{"id":1,"name":"Example team","url_path":"/teams/1","at_bats":3.1}]
                    """;
                case "/teams" -> jsonArray(10, LocalMockJsonServer::team);
                case "/teams/1" -> team(1);
                case "/games" -> jsonArray(5, LocalMockJsonServer::game);
                case "/games/1" -> game(1);
                default -> null;
            };
            if (json == null) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }
            byte[] response = json.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.length);
            exchange.getResponseBody().write(response);
        } finally {
            exchange.close();
        }
    }

    private static String jsonArray(int count, IntFunction<String> element) {
        return IntStream.rangeClosed(1, count).mapToObj(element)
            .collect(Collectors.joining(",", "[", "]"));
    }

    private static String team(int id) {
        return """
            {"id": %d, "name": "Example team", "url_path": "/teams/%d", "regulation_at_bats": 3.1}
            """.formatted(id, id);
    }

    private static String game(int id) {
        return """
            {"id": %d, "date": "2014-03-01", "start_time": "18:00", "stadium": "Example stadium"}
            """.formatted(id);
    }
}
