package com.vacazarotto.fabrick.demo.airports.service;

import com.vacazarotto.fabrick.demo.airports.api.AirportResponse;
import com.vacazarotto.fabrick.demo.airports.api.StationResponse;
import com.vacazarotto.fabrick.demo.airports.awc.AwcAirportInfoResponse;
import com.vacazarotto.fabrick.demo.airports.awc.AwcClient;
import com.vacazarotto.fabrick.demo.airports.awc.AwcStationInfoResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class AirportStationService {

    private final AwcClient awcClient;

    public AirportStationService(AwcClient awcClient) {
        this.awcClient = awcClient;
    }

    public Flux<StationResponse> findClosestStationsByAirport(String airportId, double closestBy) {
        double radius = Math.max(0.0, closestBy);
        return awcClient.getAirportByIcao(airportId)
                .flatMapMany(resp -> {
                    if (resp.getLatitude() == null || resp.getLongitude() == null) {
                        throw new AirportNotFoundException("Airport not found: " + airportId);
                    }

                    double lat = resp.getLatitude();
                    double lon = resp.getLongitude();

                    double minLat = lat - radius;
                    double maxLat = lat + radius;
                    double minLon = lon - radius;
                    double maxLon = lon + radius;

                    // getStationsInBbox returns a Mono<AwcStationInfoResponse> which contains features
                    return awcClient.getStationsInBbox(minLat, minLon, maxLat, maxLon)
                            .flatMapMany(stResp -> Flux.fromIterable(stResp.getFeatures()))
                            .map(this::toStationResponse);
                });
    }

    public Flux<AirportResponse> findClosestAirportsByStation(String stationId, double closestBy) {
        double radius = Math.max(0.0, closestBy);
        return awcClient.getStationByIcao(stationId)
                .flatMapMany(resp -> {
                    AwcStationInfoResponse.AwcStationFeature feature = resp.getFeatures()
                            .stream()
                            .findFirst()
                            .orElseThrow(() -> new StationNotFoundException("Station not found: " + stationId));

                    double[] coords = feature.getGeometry().getCoordinates(); // [lon, lat]
                    double lon = coords[0];
                    double lat = coords[1];

                    double minLat = lat - radius;
                    double maxLat = lat + radius;
                    double minLon = lon - radius;
                    double maxLon = lon + radius;

                    return awcClient.getAirportsInBbox(minLat, minLon, maxLat, maxLon)
                            .map(this::toAirportResponse);
                });
    }

    private StationResponse toStationResponse(AwcStationInfoResponse.AwcStationFeature feature) {
        double[] coords = feature.getGeometry().getCoordinates();
        double lon = coords[0];
        double lat = coords[1];
        AwcStationInfoResponse.Properties p = feature.getProperties();

        return new StationResponse(
                feature.getId(),
                p.getSite(),
                p.getState(),
                p.getCountry(),
                lat,
                lon,
                p.getElevation() != null ? p.getElevation() : 0.0
        );
    }

    private AirportResponse toAirportResponse(AwcAirportInfoResponse airport) {
        Double lat = airport.getLatitude();
        Double lon = airport.getLongitude();

        return new AirportResponse(
                airport.getIcaoId(),
                airport.getName(),
                airport.getState(),
                airport.getCountry(),
                lat != null ? lat : 0.0,
                lon != null ? lon : 0.0,
                airport.getElevation() != null ? airport.getElevation() : 0.0
        );
    }
}