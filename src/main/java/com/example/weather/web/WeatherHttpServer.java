package com.example.weather.web;

import com.example.weather.http.OpenMeteoClient;
import com.example.weather.model.WeatherResponse;
import com.example.weather.service.WeatherService;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class WeatherHttpServer {

    private final HttpServer server;
    private final WeatherService weatherService;
    private final ObjectMapper objectMapper;

    public WeatherHttpServer(int port) throws IOException {
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        this.weatherService = new WeatherService(new OpenMeteoClient());
        this.objectMapper = new ObjectMapper();

        registerRoutes();
    }

    public void start() {
        server.start();
    }

    public void stop(int delaySeconds) {
        server.stop(delaySeconds);
    }

    public int getPort() {
        return server.getAddress().getPort();
    }

    private void registerRoutes() {
        server.createContext("/api/temperature", this::handleTemperature);
        server.createContext("/assets/", this::handleStatic);
        server.createContext("/", this::handleIndex);
    }

    private void handleIndex(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendText(exchange, 405, "Method Not Allowed", "text/plain; charset=utf-8");
            return;
        }

        URI uri = exchange.getRequestURI();
        String path = uri.getPath();
        if ("/".equals(path) || "/index.html".equals(path)) {
            serveResource(exchange, "/public/index.html");
            return;
        }

        sendText(exchange, 404, "Not Found", "text/plain; charset=utf-8");
    }

    private void handleStatic(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendText(exchange, 405, "Method Not Allowed", "text/plain; charset=utf-8");
            return;
        }

        String path = exchange.getRequestURI().getPath();
        if (path == null || !path.startsWith("/assets/")) {
            sendText(exchange, 404, "Not Found", "text/plain; charset=utf-8");
            return;
        }

        if (path.contains("..")) {
            sendText(exchange, 400, "Bad Request", "text/plain; charset=utf-8");
            return;
        }

        serveResource(exchange, "/public" + path);
    }

    private void handleTemperature(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, Map.of("error", "Method Not Allowed"));
            return;
        }

        Map<String, String> query = parseQuery(exchange.getRequestURI());
        String city = query.get("city");
        if (city == null || city.trim().isEmpty()) {
            sendJson(exchange, 400, Map.of("error", "Missing required query param: city"));
            return;
        }

        try {
            WeatherResponse weather = weatherService.getWeather(city);
            WeatherResponse.CurrentWeather cw = weather.getCurrentWeather();
            if (cw == null) {
                sendJson(exchange, 502, Map.of("error", "Weather data unavailable"));
                return;
            }

            Map<String, Object> payload = new HashMap<>();
            payload.put("city", city);
            payload.put("latitude", weather.getLatitude());
            payload.put("longitude", weather.getLongitude());
            payload.put("temperatureC", cw.getTemperature());
            payload.put("windSpeedKmh", cw.getWindSpeed());
            payload.put("weatherCode", cw.getWeatherCode());
            payload.put("isDay", cw.getIsDay());
            payload.put("time", cw.getTime());

            sendJson(exchange, 200, payload);
        } catch (IllegalArgumentException e) {
            sendJson(exchange, 404, Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            sendJson(exchange, 500, Map.of("error", "Internal error", "details", safeMessage(e)));
        }
    }

    private String safeMessage(Throwable t) {
        String msg = t.getMessage();
        return msg == null ? t.getClass().getSimpleName() : msg;
    }

    private Map<String, String> parseQuery(URI uri) {
        String raw = uri.getRawQuery();
        Map<String, String> result = new HashMap<>();
        if (raw == null || raw.isEmpty()) {
            return result;
        }

        for (String pair : raw.split("&")) {
            int idx = pair.indexOf('=');
            if (idx < 0) {
                result.put(urlDecode(pair), "");
                continue;
            }
            String key = urlDecode(pair.substring(0, idx));
            String val = urlDecode(pair.substring(idx + 1));
            result.put(key, val);
        }
        return result;
    }

    private String urlDecode(String s) {
        return java.net.URLDecoder.decode(s, StandardCharsets.UTF_8);
    }

    private void serveResource(HttpExchange exchange, String classpathResource) throws IOException {
        try (InputStream in = WeatherHttpServer.class.getResourceAsStream(classpathResource)) {
            if (in == null) {
                sendText(exchange, 404, "Not Found", "text/plain; charset=utf-8");
                return;
            }

            byte[] body = readAllBytes(in);
            Headers headers = exchange.getResponseHeaders();
            headers.set("Content-Type", guessContentType(classpathResource));
            headers.set("Cache-Control", "no-cache");

            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        }
    }

    private String guessContentType(String path) {
        String contentType = URLConnection.guessContentTypeFromName(path);
        if (contentType == null) {
            if (path.endsWith(".js")) {
                return "application/javascript; charset=utf-8";
            }
            if (path.endsWith(".css")) {
                return "text/css; charset=utf-8";
            }
            if (path.endsWith(".html")) {
                return "text/html; charset=utf-8";
            }
            return "application/octet-stream";
        }
        if (contentType.startsWith("text/") || contentType.contains("javascript") || contentType.contains("json")) {
            return contentType + "; charset=utf-8";
        }
        return contentType;
    }

    private byte[] readAllBytes(InputStream in) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) >= 0) {
            baos.write(buf, 0, n);
        }
        return baos.toByteArray();
    }

    private void sendJson(HttpExchange exchange, int statusCode, Object payload) throws IOException {
        byte[] bytes = objectMapper.writeValueAsBytes(payload);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    private void sendText(HttpExchange exchange, int statusCode, String body, String contentType) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
