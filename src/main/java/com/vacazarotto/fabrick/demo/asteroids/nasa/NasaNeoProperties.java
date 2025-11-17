package com.vacazarotto.fabrick.demo.asteroids.nasa;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "nasa.neows")
public class NasaNeoProperties {

    /** Base URL for NASA NeoWs service. */
    private String baseUrl = "https://api.nasa.gov/neo/rest/v1";

    /** API key for NASA APIs. */
    private String apiKey = "DEMO_KEY";

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }
}

