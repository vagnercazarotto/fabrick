package com.vacazarotto.fabrick.demo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient nasaWebClient(
            @Value("${nasa.neows.base-url:https://api.nasa.gov/neo/rest/v1}") String baseUrl,
            @Value("${nasa.neows.api-key:DEMO_KEY}") String apiKey) {
        return WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Accept", "application/json")
                .filter((request, next) -> {
                    // Rebuild URI adding api_key as query param
                    var uri = request.url();
                    var uriWithKey = UriComponentsBuilder.fromUri(uri)
                            .queryParam("api_key", apiKey)
                            .build(true)
                            .toUri();

                    var newRequest = org.springframework.web.reactive.function.client.ClientRequest
                            .from(request)
                            .url(uriWithKey)
                            .build();

                    return next.exchange(newRequest);
                })
                .build();
    }
}
