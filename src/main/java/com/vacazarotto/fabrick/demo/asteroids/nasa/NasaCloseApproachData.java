package com.vacazarotto.fabrick.demo.asteroids.nasa;

import com.fasterxml.jackson.annotation.JsonProperty;

public class NasaCloseApproachData {

    @JsonProperty("close_approach_date")
    private String closeApproachDate; // YYYY-MM-DD

    @JsonProperty("close_approach_date_full")
    private String closeApproachDateFull; // optional

    @JsonProperty("orbiting_body")
    private String orbitingBody;

    public String getCloseApproachDate() {
        return closeApproachDate;
    }

    public void setCloseApproachDate(String closeApproachDate) {
        this.closeApproachDate = closeApproachDate;
    }

    public String getCloseApproachDateFull() {
        return closeApproachDateFull;
    }

    public void setCloseApproachDateFull(String closeApproachDateFull) {
        this.closeApproachDateFull = closeApproachDateFull;
    }

    public String getOrbitingBody() {
        return orbitingBody;
    }

    public void setOrbitingBody(String orbitingBody) {
        this.orbitingBody = orbitingBody;
    }
}

