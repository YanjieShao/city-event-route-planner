package com.cityroute.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.List;

@ConfigurationProperties(prefix = "cityroute")
public record RouteProperties(
        String timezone,
        Security security,
        Cors cors,
        Seed seed,
        Osm osm,
        Llm llm,
        Walking walking,
        Geocode geocode
) {

    public RouteProperties {
        if (geocode == null) {
            geocode = new Geocode(false, "https://nominatim.openstreetmap.org/search", Duration.ofSeconds(3));
        }
    }

    public record Security(String jwtSecret, Duration accessTokenTtl) {
    }

    public record Cors(List<String> allowedOrigins) {
    }

    public record Seed(boolean enabled) {
    }

    /**
     * Live OpenStreetMap import. Off by default so demos and tests never depend
     * on Overpass being reachable.
     */
    public record Osm(boolean enabled, String overpassUrl, Duration timeout) {
    }

    /**
     * Phrases numbers the solver already computed. A blank apiKey skips the
     * network and uses the template explainer.
     */
    public record Llm(String apiKey, String baseUrl, String model, Duration timeout) {
    }

    public record Walking(double kmPerHour, int maxLegMinutes) {
    }

    /**
     * Hotel / address lookup via OSM Nominatim. Off in tests. Not Google Maps.
     */
    public record Geocode(boolean enabled, String nominatimUrl, Duration timeout) {
    }
}
