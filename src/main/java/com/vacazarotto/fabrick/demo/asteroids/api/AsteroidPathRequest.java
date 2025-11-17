package com.vacazarotto.fabrick.demo.asteroids.api;

public class AsteroidPathRequest {

    private String fromPlanet;
    private String toPlanet;
    private String fromDate;
    private String toDate;

    public AsteroidPathRequest() {
    }

    public AsteroidPathRequest(String fromPlanet, String toPlanet, String fromDate, String toDate) {
        this.fromPlanet = fromPlanet;
        this.toPlanet = toPlanet;
        this.fromDate = fromDate;
        this.toDate = toDate;
    }

    public String getFromPlanet() {
        return fromPlanet;
    }

    public void setFromPlanet(String fromPlanet) {
        this.fromPlanet = fromPlanet;
    }

    public String getToPlanet() {
        return toPlanet;
    }

    public void setToPlanet(String toPlanet) {
        this.toPlanet = toPlanet;
    }

    public String getFromDate() {
        return fromDate;
    }

    public void setFromDate(String fromDate) {
        this.fromDate = fromDate;
    }

    public String getToDate() {
        return toDate;
    }

    public void setToDate(String toDate) {
        this.toDate = toDate;
    }
}
