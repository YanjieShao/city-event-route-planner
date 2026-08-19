package com.cityroute.place.geocode;

import com.cityroute.common.config.RouteProperties;
import com.cityroute.place.domain.City;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class StaySearchConfig {

    @Bean
    public StayGeocoder stayGeocoder(RouteProperties properties) {
        RouteProperties.Geocode geocode = properties.geocode();
        if (!geocode.enabled()) {
            return new DisabledStayGeocoder();
        }
        return new NominatimStayGeocoder(geocode.nominatimUrl(), geocode.timeout());
    }

    static final class DisabledStayGeocoder implements StayGeocoder {
        @Override
        public List<StayHit> search(City city, String query) {
            return List.of();
        }
    }
}
