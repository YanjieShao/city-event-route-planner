package com.cityroute.place.geocode;

import com.cityroute.place.domain.City;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * OSM Nominatim lookup, bounded to one curated city. Not Google Maps.
 */
public final class NominatimStayGeocoder implements StayGeocoder {

    private static final Logger log = LoggerFactory.getLogger(NominatimStayGeocoder.class);

    private final HttpClient http = HttpClient.newHttpClient();
    private final String nominatimUrl;
    private final Duration timeout;

    public NominatimStayGeocoder(String nominatimUrl, Duration timeout) {
        this.nominatimUrl = nominatimUrl;
        this.timeout = timeout;
    }

    @Override
    public List<StayHit> search(City city, String query) {
        try {
            String q = URLEncoder.encode(query + ", " + city.displayName(), StandardCharsets.UTF_8);
            URI uri = URI.create(nominatimUrl
                    + "?format=jsonv2&limit=6&bounded=1&addressdetails=0"
                    + "&q=" + q
                    + "&viewbox=" + URLEncoder.encode(city.nominatimViewBox(), StandardCharsets.UTF_8)
                    + "&countrycodes=" + city.countryCode());
            HttpRequest request = HttpRequest.newBuilder(uri)
                    .timeout(timeout)
                    .header("User-Agent", "CityEventRoutePlanner/1.0")
                    .GET()
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("Nominatim HTTP {}", response.statusCode());
                return List.of();
            }
            return parse(response.body());
        } catch (Exception ex) {
            log.warn("Nominatim lookup failed for {}: {}", city, ex.getMessage());
            return List.of();
        }
    }

    static List<StayHit> parse(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        List<StayHit> hits = new ArrayList<>();
        int start = 0;
        while (true) {
            int open = json.indexOf('{', start);
            if (open < 0) {
                break;
            }
            int close = json.indexOf('}', open);
            if (close < 0) {
                break;
            }
            String object = json.substring(open, close + 1);
            String name = field(object, "display_name");
            String lat = field(object, "lat");
            String lon = field(object, "lon");
            if (name != null && lat != null && lon != null) {
                try {
                    hits.add(new StayHit(shortName(name), Double.parseDouble(lat), Double.parseDouble(lon)));
                } catch (NumberFormatException ignored) {
                    // skip a malformed coordinate pair
                }
            }
            start = close + 1;
        }
        return hits;
    }

    static String shortName(String displayName) {
        int comma = displayName.indexOf(',');
        return comma > 0 ? displayName.substring(0, comma).trim() : displayName.trim();
    }

    private static String field(String object, String name) {
        String key = "\"" + name + "\"";
        int at = object.indexOf(key);
        if (at < 0) {
            return null;
        }
        int colon = object.indexOf(':', at + key.length());
        int quote = object.indexOf('"', colon + 1);
        if (quote < 0) {
            return null;
        }
        StringBuilder out = new StringBuilder();
        for (int i = quote + 1; i < object.length(); i++) {
            char ch = object.charAt(i);
            if (ch == '\\' && i + 1 < object.length()) {
                out.append(object.charAt(i + 1));
                i++;
                continue;
            }
            if (ch == '"') {
                break;
            }
            out.append(ch);
        }
        return out.isEmpty() ? null : out.toString();
    }
}
