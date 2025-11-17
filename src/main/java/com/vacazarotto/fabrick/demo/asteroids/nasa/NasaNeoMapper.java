package com.vacazarotto.fabrick.demo.asteroids.nasa;

import com.vacazarotto.fabrick.demo.asteroids.domain.CloseApproach;
import com.vacazarotto.fabrick.demo.asteroids.domain.Planet;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class NasaNeoMapper {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public List<CloseApproach> toCloseApproaches(NasaNeoLookupResponse response) {
        if (response == null || response.getCloseApproachData() == null) {
            return Collections.emptyList();
        }
        return response.getCloseApproachData().stream()
                .filter(Objects::nonNull)
                .map(this::toCloseApproach)
                .filter(Objects::nonNull)
                .sorted((a, b) -> a.getDate().compareTo(b.getDate()))
                .collect(Collectors.toList());
    }

    private CloseApproach toCloseApproach(NasaCloseApproachData data) {
        if (data.getCloseApproachDate() == null || data.getOrbitingBody() == null) {
            return null;
        }
        try {
            LocalDate date = LocalDate.parse(data.getCloseApproachDate(), DATE_FORMATTER);
            Planet planet = Planet.fromNasaOrbitingBody(data.getOrbitingBody());
            return new CloseApproach(date, planet);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}

