package com.aaharrx.backend.config;

import com.google.genai.Client;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GeminiConfig {

    @Value("${gemini.api-key}")
    private String apiKey;

    @Value("${gemini.model}")
    private String model;

    @Bean
    public Client geminiClient() {
        String key = (apiKey != null && !apiKey.isBlank()) ? apiKey : System.getenv("GEMINI_API_KEY");
        if (key == null || key.isBlank()) {
            key = System.getenv("GOOGLE_API_KEY");
        }
        if (key == null || key.isBlank()) {
            key = "AIzaSy_PLACEHOLDER_KEY_CONFIGURE_IN_ENV";
        }
        return Client.builder()
                .apiKey(key)
                .build();
    }

    @Bean
    public String geminiModel() {
        return model;
    }
}
