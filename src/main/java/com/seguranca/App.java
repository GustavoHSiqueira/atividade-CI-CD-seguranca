package com.seguranca;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class App {

    public static boolean isAuthorized(String providedKey, String configuredSecret) {
        return configuredSecret != null
                && !configuredSecret.isBlank()
                && providedKey != null
                && providedKey.equals(configuredSecret);
    }

    public static void main(String[] args) throws IOException {
        String apiSecretKey = System.getenv("API_SECRET_KEY");
        HttpServer server = HttpServer.create(new InetSocketAddress(8000), 0);

        server.createContext("/health", exchange -> sendJson(exchange, 200, "{\"status\":\"ok\"}"));

        server.createContext("/dados-protegidos", exchange -> {
            String query = exchange.getRequestURI().getRawQuery();
            String providedKey = extractParam(query, "chave");
            if (!isAuthorized(providedKey, apiSecretKey)) {
                sendJson(exchange, 401, "{\"erro\":\"Acesso nao autorizado\"}");
                return;
            }
            sendJson(exchange, 200, "{\"dados\":\"Informacao confidencial liberada\"}");
        });

        server.start();
        System.out.println("Servidor Java rodando na porta 8000");
    }

    private static String extractParam(String query, String key) {
        if (query == null || query.isBlank()) {
            return "";
        }
        for (String pair : query.split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2 && parts[0].equals(key)) {
                return parts[1];
            }
        }
        return "";
    }

    private static void sendJson(HttpExchange exchange, int statusCode, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
