package com.vacazarotto.fabrick.demo.asteroids.domain;

import java.time.LocalDate;

public class CloseApproach {

    private final LocalDate date;
    private final Planet planet;

    public CloseApproach(LocalDate date, Planet planet) {
        this.date = date;
        this.planet = planet;
    }

    public LocalDate getDate() {
        return date;
    }

    public Planet getPlanet() {
        return planet;
    }
}

