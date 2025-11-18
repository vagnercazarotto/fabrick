package com.vacazarotto.fabrick.demo.airports.awc;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Component
public class AwcClient {

    private final WebClient awcWebClient;

    public AwcClient(WebClient awcWebClient) {
        this.awcWebClient = awcWebClient;
    }

    @Cacheable(cacheNames = "airports", key = "#icao")
    public Mono<AwcAirportInfoResponse> getAirportByIcao(String icao) {
        return awcWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/airport/info")
                        .queryParam("ids", icao)
                        .queryParam("format", "geojson")
                        .build())
                .retrieve()
                .bodyToMono(AwcAirportInfoResponse.class)
                .onErrorMap(WebClientResponseException.class, ex -> {
                    if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                        return new RuntimeException("Airport not found: " + icao, ex);
                    }
                    return new RuntimeException("Error calling AWC airport info", ex);
                });
    }

    @Cacheable(cacheNames = "stations", key = "#icao")
    public Mono<AwcStationInfoResponse> getStationByIcao(String icao) {
        return awcWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/station/info")
                        .queryParam("ids", icao)
                        .queryParam("format", "geojson")
                        .build())
                .retrieve()
                .bodyToMono(AwcStationInfoResponse.class)
                .onErrorMap(WebClientResponseException.class, ex -> {
                    if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                        return new RuntimeException("Station not found: " + icao, ex);
                    }
                    return new RuntimeException("Error calling AWC station info", ex);
                });
    }

    public Mono<AwcStationInfoResponse> getStationsInBbox(double minLat, double minLon,
                                                           double maxLat, double maxLon) {
        return awcWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/station/info")
                        .queryParam("bbox", minLon + "," + minLat + "," + maxLon + "," + maxLat)
                        .queryParam("format", "geojson")
                        .build())
                .retrieve()
                .bodyToMono(AwcStationInfoResponse.class);
    }

    public Mono<AwcAirportInfoResponse> getAirportsInBbox(double minLat, double minLon,
                                                          double maxLat, double maxLon) {
        return awcWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/airport/info")
                        .queryParam("bbox", minLon + "," + minLat + "," + maxLon + "," + maxLat)
                        .queryParam("format", "geojson")
                        .build())
                .retrieve()
                .bodyToMono(AwcAirportInfoResponse.class);
    }
}