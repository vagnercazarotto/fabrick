package com.vacazarotto.fabrick.demo.airports.awc;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class AwcStationInfoResponse {

    @JsonProperty("features")
    private List<AwcStationFeature> features;

    public List<AwcStationFeature> getFeatures() {
        return features;
    }

    public void setFeatures(List<AwcStationFeature> features) {
        this.features = features;
    }

    public static class AwcStationFeature {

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

        @JsonProperty("site")
        private String site;

        @JsonProperty("state")
        private String state;

        @JsonProperty("country")
        private String country;

        @JsonProperty("elev")
        private Double elevation;

        public String getSite() {
            return site;
        }

        public void setSite(String site) {
            this.site = site;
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

        // [lon, lat]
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