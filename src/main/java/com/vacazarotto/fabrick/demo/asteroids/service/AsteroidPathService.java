package com.vacazarotto.fabrick.demo.asteroids.service;

import com.vacazarotto.fabrick.demo.asteroids.api.AsteroidPathResponse;
import com.vacazarotto.fabrick.demo.asteroids.api.AsteroidPathRequest;
import com.vacazarotto.fabrick.demo.asteroids.domain.CloseApproach;
import com.vacazarotto.fabrick.demo.asteroids.nasa.NasaNeoClient;
import com.vacazarotto.fabrick.demo.asteroids.nasa.NasaNeoMapper;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class AsteroidPathService {

    private final NasaNeoClient nasaNeoClient;
    private final NasaNeoMapper mapper;

    public AsteroidPathService(NasaNeoClient nasaNeoClient, NasaNeoMapper mapper) {
        this.nasaNeoClient = nasaNeoClient;
        this.mapper = mapper;
    }

    public Mono<AsteroidPathResponse> getAsteroidPaths(String asteroidId, LocalDate fromDate, LocalDate toDate) {
        if (fromDate.isAfter(toDate)) {
            return Mono.error(new InvalidRequestException("fromDate must be before or equal to toDate"));
        }
        return nasaNeoClient.getAsteroid(asteroidId)
                .map(mapper::toCloseApproaches)
                .map(closeApproaches -> filterByDate(closeApproaches, fromDate, toDate))
                .map(this::buildSegments)
                .map(segments -> new AsteroidPathResponse(asteroidId, segments));
    }

    private List<CloseApproach> filterByDate(List<CloseApproach> approaches, LocalDate fromDate, LocalDate toDate) {
        List<CloseApproach> result = new ArrayList<>();
        for (CloseApproach approach : approaches) {
            LocalDate date = approach.getDate();
            if ((date.isEqual(fromDate) || date.isAfter(fromDate)) && (date.isEqual(toDate) || date.isBefore(toDate))) {
                result.add(approach);
            }
        }
        return result;
    }

    private List<AsteroidPathRequest> buildSegments(List<CloseApproach> approaches) {
        List<AsteroidPathRequest> segments = new ArrayList<>();
        if (approaches.size() < 2) {
            return segments;
        }
        CloseApproach blockStart = approaches.get(0);
        for (int i = 1; i < approaches.size(); i++) {
            CloseApproach current = approaches.get(i);
            if (!blockStart.getPlanet().equals(current.getPlanet())) {
                // planet changed: create a segment from the first occurrence of the previous planet
                segments.add(new AsteroidPathRequest(
                        blockStart.getPlanet().toString(),
                        current.getPlanet().toString(),
                        blockStart.getDate().toString(),
                        current.getDate().toString()
                ));
                // start a new block from the first occurrence of the new planet
                blockStart = current;
            }
            // if same planet, keep blockStart as the earliest occurrence
        }
        return segments;
    }
}
