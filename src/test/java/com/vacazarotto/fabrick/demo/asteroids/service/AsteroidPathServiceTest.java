package com.vacazarotto.fabrick.demo.asteroids.service;

import com.vacazarotto.fabrick.demo.asteroids.api.AsteroidPathRequest;
import com.vacazarotto.fabrick.demo.asteroids.api.AsteroidPathResponse;
import com.vacazarotto.fabrick.demo.asteroids.domain.CloseApproach;
import com.vacazarotto.fabrick.demo.asteroids.domain.Planet;
import com.vacazarotto.fabrick.demo.asteroids.nasa.NasaNeoClient;
import com.vacazarotto.fabrick.demo.asteroids.nasa.NasaNeoLookupResponse;
import com.vacazarotto.fabrick.demo.asteroids.nasa.NasaNeoMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class AsteroidPathServiceTest {

    private NasaNeoClient nasaNeoClient;
    private NasaNeoMapper mapper;
    private AsteroidPathService service;

    @BeforeEach
    void setUp() {
        nasaNeoClient = Mockito.mock(NasaNeoClient.class);
        mapper = Mockito.mock(NasaNeoMapper.class);
        service = new AsteroidPathService(nasaNeoClient, mapper);
    }

    @Test
    void buildsSegmentsSkippingSamePlanetSequences() {
        NasaNeoLookupResponse response = new NasaNeoLookupResponse();
        when(nasaNeoClient.getAsteroid(anyString())).thenReturn(Mono.just(response));

        List<CloseApproach> approaches = List.of(
                new CloseApproach(LocalDate.parse("1917-04-30"), Planet.JUPITER),
                new CloseApproach(LocalDate.parse("1920-05-01"), Planet.JUPITER),
                new CloseApproach(LocalDate.parse("1930-06-01"), Planet.EARTH),
                new CloseApproach(LocalDate.parse("1937-02-04"), Planet.EARTH),
                new CloseApproach(LocalDate.parse("1950-08-07"), Planet.JUPITER),
                new CloseApproach(LocalDate.parse("1991-06-22"), Planet.JUPITER)
        );

        when(mapper.toCloseApproaches(response)).thenReturn(approaches);

        Mono<AsteroidPathResponse> result = service.getAsteroidPaths("1", LocalDate.parse("1900-01-01"), LocalDate.parse("2000-01-01"));

        StepVerifier.create(result)
                .assertNext(r -> {
                    List<AsteroidPathRequest> paths = r.getPaths();
                    assertThat(paths).hasSize(2);

                    AsteroidPathRequest first = paths.get(0);
                    assertThat(first.getFromPlanet()).isEqualTo("JUPITER");
                    assertThat(first.getToPlanet()).isEqualTo("EARTH");
                    assertThat(first.getFromDate()).isEqualTo("1917-04-30");
                    assertThat(first.getToDate()).isEqualTo("1930-06-01");

                    AsteroidPathRequest second = paths.get(1);
                    assertThat(second.getFromPlanet()).isEqualTo("EARTH");
                    assertThat(second.getToPlanet()).isEqualTo("JUPITER");
                    assertThat(second.getFromDate()).isEqualTo("1930-06-01");
                    assertThat(second.getToDate()).isEqualTo("1950-08-07");
                })
                .verifyComplete();
    }

    @Test
    void returnsEmptyWhenLessThanTwoApproaches() {
        NasaNeoLookupResponse response = new NasaNeoLookupResponse();
        when(nasaNeoClient.getAsteroid(anyString())).thenReturn(Mono.just(response));

        List<CloseApproach> approaches = List.of(
                new CloseApproach(LocalDate.parse("1917-04-30"), Planet.JUPITER)
        );

        when(mapper.toCloseApproaches(response)).thenReturn(approaches);

        Mono<AsteroidPathResponse> result = service.getAsteroidPaths("1", LocalDate.parse("1900-01-01"), LocalDate.parse("2000-01-01"));

        StepVerifier.create(result)
                .assertNext(r -> assertThat(r.getPaths()).isEmpty())
                .verifyComplete();
    }

    @Test
    void throwsInvalidRequestWhenFromDateAfterToDate() {
        Mono<AsteroidPathResponse> result = service.getAsteroidPaths(
                "1",
                LocalDate.parse("2000-01-02"),
                LocalDate.parse("2000-01-01"));

        StepVerifier.create(result)
                .expectErrorSatisfies(throwable -> assertThat(throwable)
                        .isInstanceOf(InvalidRequestException.class)
                        .hasMessage("fromDate must be before or equal to toDate"))
                .verify();
    }
}
