package com.app_meteo;

import com.app_meteo.model.WheaterData;
import com.app_meteo.service.WeatherService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Executors;

public class WebServer {

    private static final int DEFAULT_PORT = 8080;
    private final HttpServer server;
    private final WeatherService weatherService;

    public WebServer() throws IOException {
        this(DEFAULT_PORT);
    }

    public WebServer(int port) throws IOException {
        this.weatherService = new WeatherService();
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        this.server.createContext("/", new StaticHandler());
        this.server.createContext("/api/weather", new WeatherHandler());
        this.server.setExecutor(Executors.newFixedThreadPool(4));
    }

    public void start() {
        this.server.start();
        System.out.printf("Server avviato su http://localhost:%d%n", this.server.getAddress().getPort());
        System.out.println("Premi CTRL+C per interrompere il server.");
    }

    public void stop() {
        this.server.stop(0);
    }

    public int getPort() {
        return this.server.getAddress().getPort();
    }

    private class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path == null || path.isBlank() || "/".equals(path)) {
                path = "/index.html";
            }

            if (path.contains("..")) {
                sendText(exchange, 403, "Accesso proibito");
                return;
            }

            String resourceName = path.startsWith("/") ? path.substring(1) : path;
            if (resourceName.isBlank()) {
                resourceName = "index.html";
            }

            InputStream stream = WebServer.class.getClassLoader().getResourceAsStream(resourceName);
            if (stream == null) {
                sendText(exchange, 404, "Risorsa non trovata: " + resourceName);
                return;
            }

            byte[] body = stream.readAllBytes();
            exchange.getResponseHeaders().set("Content-Type", getContentType(resourceName));
            exchange.getResponseHeaders().set("Cache-Control", "no-cache");
            exchange.sendResponseHeaders(200, body.length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(body);
            }
        }
    }

    private class WeatherHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().set("Allow", "GET");
                sendJson(exchange, 405, Map.of("error", "Metodo non supportato. Usa GET."));
                return;
            }

            Map<String, String> query = parseQuery(exchange.getRequestURI().getRawQuery());
            String city = query.get("city");
            String source = query.getOrDefault("source", "local");

            if (city == null || city.isBlank()) {
                sendJson(exchange, 400, Map.of("error", "Parametro 'city' mancante o vuoto."));
                return;
            }

            Optional<WheaterData> weatherData;
            String sourceUsed;

            if ("api".equalsIgnoreCase(source)) {
                weatherData = weatherService.getWeatherForCityFromApi(city);
                sourceUsed = "api";
            } else if ("auto".equalsIgnoreCase(source)) {
                weatherData = weatherService.getWeatherForCity(city, true);
                sourceUsed = "auto";
            } else {
                weatherData = weatherService.getWeatherForCity(city);
                sourceUsed = "local";
            }

            if (weatherData.isEmpty()) {
                sendJson(exchange, 404, Map.of("error", "Nessun dato disponibile per la città richiesta.", "source", sourceUsed));
                return;
            }

            WheaterData data = weatherData.get();
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("city", city.trim());
            payload.put("source", sourceUsed);
            payload.put("temperature", data.getTemperature());
            payload.put("windSpeed", data.getWindSpeed());
            payload.put("humidity", data.getHumidity());
            payload.put("precipitation", data.getPrecipitation());
            payload.put("description", data.getDescription());

            sendJson(exchange, 200, payload);
        }
    }

    private void sendText(HttpExchange exchange, int status, String message) throws IOException {
        byte[] bytes = message.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void sendJson(HttpExchange exchange, int status, Map<String, ?> payload) throws IOException {
        String json = toJson(payload);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private Map<String, String> parseQuery(String rawQuery) {
        Map<String, String> query = new LinkedHashMap<>();
        if (rawQuery == null || rawQuery.isBlank()) {
            return query;
        }

        for (String pair : rawQuery.split("&")) {
            if (pair.isBlank()) {
                continue;
            }
            String[] parts = pair.split("=", 2);
            String key = decode(parts[0]);
            String value = parts.length > 1 ? decode(parts[1]) : "";
            query.put(key, value);
        }
        return query;
    }

    private String decode(String value) {
        try {
            return URLDecoder.decode(value, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            return value;
        }
    }

    private String getContentType(String resourceName) {
        if (resourceName.endsWith(".html")) {
            return "text/html; charset=UTF-8";
        }
        if (resourceName.endsWith(".js")) {
            return "application/javascript; charset=UTF-8";
        }
        if (resourceName.endsWith(".css")) {
            return "text/css; charset=UTF-8";
        }
        if (resourceName.endsWith(".json")) {
            return "application/json; charset=UTF-8";
        }
        return "application/octet-stream";
    }

    private static String toJson(Map<String, ?> payload) {
        StringBuilder builder = new StringBuilder();
        builder.append("{");
        boolean first = true;
        for (Map.Entry<String, ?> entry : payload.entrySet()) {
            if (!first) {
                builder.append(',');
            }
            first = false;
            builder.append('"').append(escape(entry.getKey())).append('"').append(':');
            Object value = entry.getValue();
            if (value == null) {
                builder.append("null");
            } else if (value instanceof Number || value instanceof Boolean) {
                builder.append(value.toString());
            } else {
                builder.append('"').append(escape(value.toString())).append('"');
            }
        }
        builder.append("}");
        return builder.toString();
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
