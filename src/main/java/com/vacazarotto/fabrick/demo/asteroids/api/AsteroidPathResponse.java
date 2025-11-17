package com.vacazarotto.fabrick.demo.asteroids.api;

import java.util.List;

public class AsteroidPathResponse {

    private String asteroidId;
    private List<AsteroidPathRequest> paths;

    public AsteroidPathResponse() {
    }

    public AsteroidPathResponse(String asteroidId, List<AsteroidPathRequest> paths) {
        this.asteroidId = asteroidId;
        this.paths = paths;
    }

    public String getAsteroidId() {
        return asteroidId;
    }

    public void setAsteroidId(String asteroidId) {
        this.asteroidId = asteroidId;
    }

    public List<AsteroidPathRequest> getPaths() {
        return paths;
    }

    public void setPaths(List<AsteroidPathRequest> paths) {
        this.paths = paths;
    }
}

