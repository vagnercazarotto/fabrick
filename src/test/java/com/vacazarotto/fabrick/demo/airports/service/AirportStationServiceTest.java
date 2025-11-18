package com.vacazarotto.fabrick.demo.airports.service;

import com.vacazarotto.fabrick.demo.airports.awc.AwcAirportInfoResponse;
import com.vacazarotto.fabrick.demo.airports.awc.AwcClient;
import com.vacazarotto.fabrick.demo.airports.awc.AwcStationInfoResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

public class AirportStationServiceTest {

    private AwcClient awcClient;
    private AirportStationService service;

    @BeforeEach
    void setUp() {
        awcClient = Mockito.mock(AwcClient.class);
        service = new AirportStationService(awcClient);
    }

    @Test
    void findsStationsAroundAirport() {
        // Mock airport info as a flat AwcAirportInfoResponse (METAR-like)
        AwcAirportInfoResponse airportResp = new AwcAirportInfoResponse();
        airportResp.setIcaoId("KDEN");
        airportResp.setName("DENVER/DENVER_INTL");
        airportResp.setState("CO");
        airportResp.setCountry("US");
        airportResp.setLatitude(39.8617);
        airportResp.setLongitude(-104.6732);
        airportResp.setElevation(1656.6);

        when(awcClient.getAirportByIcao(eq("KDEN"))).thenReturn(Mono.just(airportResp));

        // Mock station info in bbox as GeoJSON AwcStationInfoResponse
        AwcStationInfoResponse stationsResp = new AwcStationInfoResponse();
        AwcStationInfoResponse.AwcStationFeature stFeature = new AwcStationInfoResponse.AwcStationFeature();
        AwcStationInfoResponse.Geometry stGeom = new AwcStationInfoResponse.Geometry();
        stGeom.setCoordinates(new double[]{-104.816, 38.971});
        AwcStationInfoResponse.Properties stProps = new AwcStationInfoResponse.Properties();
        stProps.setSite("Air Force Academy Arfld");
        stProps.setState("CO");
        stProps.setCountry("US");
        stProps.setElevation(2003.0);
        stFeature.setId("KAFF");
        stFeature.setGeometry(stGeom);
        stFeature.setProperties(stProps);
        stationsResp.setFeatures(List.of(stFeature));

        when(awcClient.getStationsInBbox(anyDouble(), anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(Mono.just(stationsResp));

        StepVerifier.create(service.findClosestStationsByAirport("KDEN", 1.0))
                .expectNextMatches(station -> station.getId().equals("KAFF")
                        && station.getSite().equals("Air Force Academy Arfld"))
                .verifyComplete();
    }
}