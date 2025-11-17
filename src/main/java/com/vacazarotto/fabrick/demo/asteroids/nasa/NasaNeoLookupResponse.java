package com.vacazarotto.fabrick.demo.asteroids.nasa;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class NasaNeoLookupResponse {

    private String id;

    private String name;

    @JsonProperty("close_approach_data")
    private List<NasaCloseApproachData> closeApproachData;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<NasaCloseApproachData> getCloseApproachData() {
        return closeApproachData;
    }

    public void setCloseApproachData(List<NasaCloseApproachData> closeApproachData) {
        this.closeApproachData = closeApproachData;
    }
}

