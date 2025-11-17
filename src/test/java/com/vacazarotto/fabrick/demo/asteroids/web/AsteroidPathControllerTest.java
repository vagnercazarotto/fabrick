package com.vacazarotto.fabrick.demo.asteroids.web;

import com.vacazarotto.fabrick.demo.asteroids.api.AsteroidPathRequest;
import com.vacazarotto.fabrick.demo.asteroids.api.AsteroidPathResponse;
import com.vacazarotto.fabrick.demo.asteroids.service.AsteroidPathService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@WebFluxTest(controllers = AsteroidPathController.class)
@Import(AsteroidPathControllerTest.TestConfig.class)
class AsteroidPathControllerTest {

    @TestConfiguration
    static class TestConfig {
        @Bean
        @Primary
        AsteroidPathService asteroidPathService() {
            return Mockito.mock(AsteroidPathService.class);
        }
    }

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private AsteroidPathService asteroidPathService;

    @Test
    void getAsteroidPaths_withExplicitDates_returnsResponse() {
        String asteroidId = "1";
        LocalDate from = LocalDate.parse("1900-01-01");
        LocalDate to = LocalDate.parse("2000-01-01");

        List<AsteroidPathRequest> paths = List.of(
                new AsteroidPathRequest("JUPITER", "EARTH", "1917-04-30", "1930-06-01")
        );
        AsteroidPathResponse response = new AsteroidPathResponse(asteroidId, paths);

        when(asteroidPathService.getAsteroidPaths(eq(asteroidId), eq(from), eq(to)))
                .thenReturn(Mono.just(response));

        webTestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/fabrick/v1.0/asteroids/{id}/paths")
                        .queryParam("fromDate", from)
                        .queryParam("toDate", to)
                        .build(asteroidId))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.asteroidId").isEqualTo(asteroidId)
                .jsonPath("$.paths[0].fromPlanet").isEqualTo("JUPITER")
                .jsonPath("$.paths[0].toPlanet").isEqualTo("EARTH")
                .jsonPath("$.paths[0].fromDate").isEqualTo("1917-04-30")
                .jsonPath("$.paths[0].toDate").isEqualTo("1930-06-01");
    }

    @Test
    void getAsteroidPaths_withoutDates_usesDefaults() {
        String asteroidId = "1";
        Mockito.when(asteroidPathService.getAsteroidPaths(eq(asteroidId), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Mono.just(new AsteroidPathResponse(asteroidId, List.of())));

        webTestClient.get()
                .uri("/api/fabrick/v1.0/asteroids/{id}/paths", asteroidId)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.asteroidId").isEqualTo(asteroidId)
                .jsonPath("$.paths").isArray();

        Mockito.verify(asteroidPathService)
                .getAsteroidPaths(eq(asteroidId), any(LocalDate.class), any(LocalDate.class));
    }
}
