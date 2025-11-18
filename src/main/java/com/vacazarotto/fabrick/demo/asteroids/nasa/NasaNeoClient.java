package com.vacazarotto.fabrick.demo.asteroids.nasa;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Component
public class NasaNeoClient {

    private final WebClient nasaWebClient;

    public NasaNeoClient(WebClient nasaWebClient) {
        this.nasaWebClient = nasaWebClient;
    }

    @Cacheable(cacheNames = "asteroids", key = "#asteroidId")
    public Mono<NasaNeoLookupResponse> getAsteroid(String asteroidId) {
        return nasaWebClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/neo/{id}")
                        .build(asteroidId))
                .retrieve()
                .bodyToMono(NasaNeoLookupResponse.class)
                .onErrorMap(WebClientResponseException.class, ex -> {
                    if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                        return new AsteroidNotFoundException("Asteroid not found: " + asteroidId, ex);
                    }

                    String detail = String.format(
                            "Error calling NASA service (status=%s, body=%s)",
                            ex.getStatusCode(),
                            ex.getResponseBodyAsString()
                    );
                    return new NasaServiceException(detail, ex);
                });
    }
}
