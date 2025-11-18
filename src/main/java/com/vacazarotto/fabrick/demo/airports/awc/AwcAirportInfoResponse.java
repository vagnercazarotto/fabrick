package com.vacazarotto.fabrick.demo.airports.awc;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class AwcAirportInfoResponse {

    @JsonProperty("features")
    private List<AwcAirportFeature> features;

    public List<AwcAirportFeature> getFeatures() {
        return features;
    }

    public void setFeatures(List<AwcAirportFeature> features) {
        this.features = features;
    }

    public static class AwcAirportFeature {

        @JsonProperty("id")
        private String id;

        @JsonProperty("properties")
        private Properties properties;

        @JsonProperty("geometry")
        private Geometry geometry;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public Properties getProperties() {
            return properties;
        }

        public void setProperties(Properties properties) {
            this.properties = properties;
        }

        public Geometry getGeometry() {
            return geometry;
        }

        public void setGeometry(Geometry geometry) {
            this.geometry = geometry;
        }
    }

    public static class Properties {

        @JsonProperty("name")
        private String name;

        @JsonProperty("state")
        private String state;

        @JsonProperty("country")
        private String country;

        @JsonProperty("elev")
        private Double elevation;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getState() {
            return state;
        }

        public void setState(String state) {
            this.state = state;
        }

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public Double getElevation() {
            return elevation;
        }

        public void setElevation(Double elevation) {
            this.elevation = elevation;
        }
    }

    public static class Geometry {

        // AWC uses [lon, lat]
        @JsonProperty("coordinates")
        private double[] coordinates;

        public double[] getCoordinates() {
            return coordinates;
        }

        public void setCoordinates(double[] coordinates) {
            this.coordinates = coordinates;
        }
    }
}