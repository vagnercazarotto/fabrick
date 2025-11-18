package com.vacazarotto.fabrick.demo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient nasaWebClient(
            @Value("${nasa.neows.base-url:https://api.nasa.gov/neo/rest/v1}") String baseUrl,
            @Value("${nasa.neows.api-key}") String apiKey) {
        return WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("api_key", apiKey)
                .build();
    }

    @Bean
    public WebClient awcWebClient(
            @Value("${awc.base-url:https://aviationweather.gov/api}") String baseUrl) {
        return WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }
}