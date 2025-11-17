package com.vacazarotto.fabrick.demo.asteroids.web;

import com.vacazarotto.fabrick.demo.asteroids.api.AsteroidPathResponse;
import com.vacazarotto.fabrick.demo.asteroids.service.AsteroidPathService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/fabrick/v1.0/asteroids")
public class AsteroidPathController {

    private final AsteroidPathService asteroidPathService;

    public AsteroidPathController(AsteroidPathService asteroidPathService) {
        this.asteroidPathService = asteroidPathService;
    }

    @GetMapping("/{asteroidId}/paths")
    public Mono<AsteroidPathResponse> getAsteroidPaths(
            @PathVariable String asteroidId,
            @RequestParam(name = "fromDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(name = "toDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {

        LocalDate defaultTo = toDate != null ? toDate : LocalDate.now();
        LocalDate defaultFrom = fromDate != null ? fromDate : defaultTo.minusYears(100);

        return asteroidPathService.getAsteroidPaths(asteroidId, defaultFrom, defaultTo);
    }
}

