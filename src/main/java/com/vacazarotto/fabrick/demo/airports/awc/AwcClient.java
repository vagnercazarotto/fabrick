package com.vacazarotto.fabrick.demo.airports.awc;

import com.vacazarotto.fabrick.demo.airports.service.AirportNotFoundException;
import com.vacazarotto.fabrick.demo.airports.service.StationNotFoundException;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collections;

@Component
public class AwcClient {

    private final WebClient awcWebClient;

    public AwcClient(WebClient awcWebClient) {
        this.awcWebClient = awcWebClient;
    }

    /**
     * Airport info by ICAO using /api/data/airport with ids={icao}&format=json.
     */
    @Cacheable(cacheNames = "airports", key = "#icao")
    public Mono<AwcAirportInfoResponse> getAirportByIcao(String icao) {
        return awcWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/data/airport")
                        .queryParam("ids", icao)
                        .queryParam("format", "json")
                        .build())
                .retrieve()
                .bodyToFlux(AwcAirportInfoResponse.class)
                .singleOrEmpty()
                .switchIfEmpty(Mono.error(new AirportNotFoundException("Airport not found: " + icao)))
                .onErrorMap(WebClientResponseException.class, ex -> {
                    if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                        return new AirportNotFoundException("Airport not found: " + icao, ex);
                    }
                    return new RuntimeException("Error calling AWC airport info", ex);
                });
    }

    /**
     * Station info by ICAO using /api/data/stationinfo with ids={icao}&format=json.
     */
    @Cacheable(cacheNames = "stations", key = "#icao")
    public Mono<AwcStationInfoResponse> getStationByIcao(String icao) {
        return awcWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/data/stationinfo")
                        .queryParam("ids", icao)
                        .queryParam("format", "geojson")
                        .build())
                .retrieve()
                .bodyToMono(AwcStationInfoResponse.class)
                .flatMap(resp -> {
                    if (resp.getFeatures() == null || resp.getFeatures().isEmpty()) {
                        return Mono.error(new StationNotFoundException("Station not found: " + icao));
                    }
                    return Mono.just(resp);
                })
                .onErrorMap(WebClientResponseException.class, ex -> {
                    if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                        return new StationNotFoundException("Station not found: " + icao, ex);
                    }
                    return new RuntimeException("Error calling AWC station info", ex);
                });
    }

    /**
     * Stations in a bounding box using /api/data/stationinfo with bbox parameter.
     * A 404 from upstream is treated as "no stations".
     */
    public Mono<AwcStationInfoResponse> getStationsInBbox(double minLat, double minLon,
                                                           double maxLat, double maxLon) {
        return awcWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/data/stationinfo")
                        .queryParam("bbox", minLat + "," + minLon + "," + maxLat + "," + maxLon)
                        .queryParam("format", "geojson")
                        .build())
                .retrieve()
                .bodyToMono(AwcStationInfoResponse.class)
                .onErrorResume(WebClientResponseException.class, ex -> {
                    if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                        AwcStationInfoResponse empty = new AwcStationInfoResponse();
                        empty.setFeatures(Collections.emptyList());
                        return Mono.just(empty);
                    }
                    return Mono.error(new RuntimeException("Error calling AWC stations bbox", ex));
                });
    }

    /**
     * Airports in a bounding box using /api/data/airport with bbox parameter.
     * The AWC schema says /api/data/airport supports bbox and returns an array of airports.
     */
    public Flux<AwcAirportInfoResponse> getAirportsInBbox(double minLat, double minLon,
                                                          double maxLat, double maxLon) {
        return awcWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/data/airport")
                        .queryParam("bbox", minLat + "," + minLon + "," + maxLat + "," + maxLon)
                        .queryParam("format", "json")
                        .build())
                .retrieve()
                .bodyToFlux(AwcAirportInfoResponse.class)
                .onErrorResume(WebClientResponseException.class, ex -> {
                    if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                        return Flux.empty();
                    }
                    return Flux.error(new RuntimeException("Error calling AWC airports bbox", ex));
                });
    }
}