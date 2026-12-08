package com.example.healthnotify;

public record AppConfig(String baseUrl, String apiKey) {
    public static AppConfig fromEnvironment() {
        String key = System.getenv("INFRAI_API_KEY");
        if (key == null || key.isBlank()) {
            throw new IllegalStateException("INFRAI_API_KEY is required");
        }
        return new AppConfig("https://api.infrai.cc/v1", key);
    }
}
