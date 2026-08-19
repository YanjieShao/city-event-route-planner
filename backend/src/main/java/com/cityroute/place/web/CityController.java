package com.cityroute.place.web;

import com.cityroute.place.domain.City;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/cities")
public class CityController {

    @GetMapping
    public List<CityJson> list() {
        return Arrays.stream(City.values()).map(CityJson::from).toList();
    }

    public record CityJson(
            City id,
            String name,
            String country,
            String timezone,
            String currency,
            String originName,
            double originLat,
            double originLng,
            String transitName
    ) {
        static CityJson from(City city) {
            return new CityJson(
                    city,
                    city.displayName(),
                    city.country(),
                    city.timezone(),
                    city.currency(),
                    city.originName(),
                    city.origin().lat(),
                    city.origin().lng(),
                    city.transitName());
        }
    }
}
