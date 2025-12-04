/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.evaluator.ai;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

/**
 * Configuration class for DeepSeek AI REST API integration.
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
@Configuration
@ConfigurationProperties(prefix = "deepseek")
@Data
public class DeepSeekRestConfig {
    private String apiKey;
    private String apiUrl;
    private String model;
    private double temperature;
    private int maxTokens;

    @Bean
    public RestClient restClient() {
        // Configure RestClient with base URL and auth header
        return RestClient.builder()
                .baseUrl(getApiUrl())
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + getApiKey())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
}
