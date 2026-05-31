package dev.akbayin.readinglistapp.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "google-books")
public record GoogleBooksProperties(String baseUrl, String apiKey) {}
