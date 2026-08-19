package com.cityroute.place.web;

import com.cityroute.place.domain.City;
import com.cityroute.place.geocode.StayGeocoder;
import com.cityroute.place.geocode.StayHit;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stays")
public class StayController {

    private final StayGeocoder geocoder;

    public StayController(StayGeocoder geocoder) {
        this.geocoder = geocoder;
    }

    @GetMapping
    public List<StayJson> search(@RequestParam City city, @RequestParam String q) {
        String query = q == null ? "" : q.trim();
        if (query.length() < 2) {
            return List.of();
        }
        return geocoder.search(city, query).stream().map(StayJson::from).toList();
    }

    public record StayJson(String name, double lat, double lng) {
        static StayJson from(StayHit hit) {
            return new StayJson(hit.name(), hit.lat(), hit.lng());
        }
    }
}
