package com.example.healthnotify;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

public final class InfraiClient {
    private final AppConfig config;
    private final HttpClient http;

    public InfraiClient(AppConfig config) {
        this.config = config;
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    public String request(String method, String path, String json, Map<String, String> query) {
        String url = config.baseUrl() + path;
        if (!query.isEmpty()) {
            url += "?" + query.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()).reduce((a, b) -> a + "&" + b).orElse("");
        }
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url))
                        .timeout(Duration.ofSeconds(30))
                        .header("Authorization", "Bearer " + config.apiKey())
                        .header("Content-Type", "application/json")
                        .method(method, HttpRequest.BodyPublishers.ofString(json == null ? "{}" : json));
                HttpResponse<String> response = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
                String body = response.body();
                boolean ok = body.contains("\"ok\":true") || body.contains("\"ok\": true");
                if (!ok) {
                    throw new InfraiException(body, response.statusCode());
                }
                return body;
            } catch (IOException | InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new InfraiException(e.getMessage(), 0);
            } catch (InfraiException e) {
                if (e.status() == 429 && attempt < 2) {
                    try { Thread.sleep((long) Math.pow(2, attempt) * 500); }
                    catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); throw e; }
                    continue;
                }
                throw e;
            }
        }
        throw new InfraiException("request attempts exhausted", 429);
    }

    public String emailSend(String to, String subject, String html) {
        return request("POST", "/email/send", "{\"to\":\"" + quote(to) + "\",\"subject\":\"" + quote(subject) + "\",\"html\":\"" + quote(html) + "\"}", Map.of());
    }

    private static String quote(String value) { return value.replace("\\", "\\\\").replace("\"", "\\\""); }
}
