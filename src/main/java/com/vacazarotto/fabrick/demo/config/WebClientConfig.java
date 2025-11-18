package com.vacazarotto.fabrick.demo.config;

import com.vacazarotto.fabrick.demo.asteroids.nasa.NasaNeoProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient nasaWebClient(NasaNeoProperties properties) {
        return WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                .filter((request, next) -> {
                    UriComponentsBuilder builder = UriComponentsBuilder
                            .fromUri(request.url())
                            .queryParam("api_key", properties.getApiKey());
                    ClientRequest newRequest = ClientRequest.from(request)
                            .url(builder.build(true).toUri())
                            .build();
                    return next.exchange(newRequest);
                })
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