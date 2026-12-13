package com.demo;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class App {
    private static final String VERSION = "1.1.0";
    private static final Calculator calc = new Calculator();

    public static void main(String[] args) throws Exception {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/", App::handleStatic);
        server.createContext("/health", ex ->
            send(ex, 200, "application/json", "{\"status\":\"UP\"}"));
        server.createContext("/api/info", ex ->
            send(ex, 200, "application/json",
                 "{\"app\":\"devops-java-demo\",\"version\":\"" + VERSION + "\"}"));
        server.createContext("/api/calc", App::handleCalc);

        server.start();
        System.out.println("Server started on port " + port);
    }

    // Serves files from src/main/resources/static
    private static void handleStatic(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/")) path = "/index.html";
        if (path.contains("..")) {
            send(ex, 400, "text/plain", "Bad request");
            return;
        }
        try (InputStream in = App.class.getResourceAsStream("/static" + path)) {
            if (in == null) {
                send(ex, 404, "text/plain", "Not found");
                return;
            }
            byte[] data = in.readAllBytes();
            ex.getResponseHeaders().add("Content-Type", contentType(path));
            ex.sendResponseHeaders(200, data.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(data); }
        }
    }

    // GET /api/calc?op=add&a=10&b=5
    private static void handleCalc(HttpExchange ex) throws IOException {
        Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
        try {
            int a = Integer.parseInt(q.getOrDefault("a", ""));
            int b = Integer.parseInt(q.getOrDefault("b", ""));
            int result;
            switch (q.getOrDefault("op", "")) {
                case "add":      result = calc.add(a, b); break;
                case "subtract": result = calc.subtract(a, b); break;
                case "multiply": result = calc.multiply(a, b); break;
                case "divide":   result = calc.divide(a, b); break;
                default:
                    send(ex, 400, "application/json", "{\"error\":\"Unknown operation\"}");
                    return;
            }
            send(ex, 200, "application/json", "{\"result\":" + result + "}");
        } catch (NumberFormatException e) {
            send(ex, 400, "application/json", "{\"error\":\"A and B must be whole numbers\"}");
        } catch (IllegalArgumentException e) {
            send(ex, 400, "application/json", "{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    private static Map<String, String> parseQuery(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null) return map;
        for (String pair : raw.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) map.put(kv[0], kv[1]);
        }
        return map;
    }

    private static String contentType(String path) {
        if (path.endsWith(".html")) return "text/html; charset=utf-8";
        if (path.endsWith(".css"))  return "text/css; charset=utf-8";
        if (path.endsWith(".js"))   return "application/javascript; charset=utf-8";
        if (path.endsWith(".svg"))  return "image/svg+xml";
        if (path.endsWith(".png"))  return "image/png";
        return "application/octet-stream";
    }

    private static void send(HttpExchange ex, int code, String type, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", type);
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }
}