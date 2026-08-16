package com.cityroute.place.catalog;

import com.cityroute.common.config.RouteProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Overpass around Dublin. Off unless {@code cityroute.osm.enabled=true}.
 * Tests must not enable this flag.
 */
@Component
@ConditionalOnProperty(name = "cityroute.osm.enabled", havingValue = "true")
public class OverpassPoiCatalog implements PoiCatalog {

    private static final Logger log = LoggerFactory.getLogger(OverpassPoiCatalog.class);
    private static final Pattern ELEMENT = Pattern.compile(
            "\\{\"type\":\"node\",\"id\":(\\d+),\"lat\":([0-9.\\-]+),\"lon\":([0-9.\\-]+),\"tags\":\\{([^}]*)\\}");
    private static final Pattern NAME = Pattern.compile("\"name\":\"((?:\\\\.|[^\"\\\\])*)\"");
    private static final Pattern TOURISM = Pattern.compile("\"tourism\":\"((?:\\\\.|[^\"\\\\])*)\"");

    private static final String QUERY = """
            [out:json][timeout:25];
            (
              node["tourism"~"museum|gallery|attraction|artwork"](53.32,-6.35,53.37,-6.20);
            );
            out body;
            """;

    private final RouteProperties properties;
    private final HttpClient http = HttpClient.newHttpClient();

    public OverpassPoiCatalog(RouteProperties properties) {
        this.properties = properties;
    }

    @Override
    public List<ImportedPoi> fetchDublinPois() {
        try {
            String encoded = URLEncoder.encode(QUERY, StandardCharsets.UTF_8);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(properties.osm().overpassUrl() + "?data=" + encoded))
                    .timeout(properties.osm().timeout())
                    .GET()
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("Overpass HTTP {}", response.statusCode());
                return List.of();
            }
            return parse(response.body());
        } catch (Exception ex) {
            log.warn("Overpass fetch failed", ex);
            return List.of();
        }
    }

    static List<ImportedPoi> parse(String json) {
        List<ImportedPoi> pois = new ArrayList<>();
        Matcher element = ELEMENT.matcher(json);
        while (element.find()) {
            String osmId = element.group(1);
            double lat = Double.parseDouble(element.group(2));
            double lng = Double.parseDouble(element.group(3));
            String tags = element.group(4);
            Matcher name = NAME.matcher(tags);
            if (!name.find()) {
                continue;
            }
            Matcher tourism = TOURISM.matcher(tags);
            String hint = tourism.find() ? tourism.group(1) : "attraction";
            pois.add(new ImportedPoi(osmId, unescape(name.group(1)), hint, lat, lng,
                    "Imported from OpenStreetMap (" + hint + ")"));
        }
        return pois;
    }

    private static String unescape(String value) {
        return value.replace("\\\"", "\"").replace("\\/", "/");
    }
}
