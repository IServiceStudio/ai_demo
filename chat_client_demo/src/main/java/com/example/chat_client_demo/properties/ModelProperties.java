package com.example.chat_client_demo.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

@ConfigurationProperties(prefix = "llm")
public record ModelProperties(Map<String, ModelSpec> models) {
    public record ModelSpec(String baseUrl, String apiKey, String model, double temperature) {
    }
}
