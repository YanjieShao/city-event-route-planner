package com.cityroute.place.geocode;

import com.cityroute.common.config.RouteProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StaySearchConfig {

    @Bean
    public StayGeocoder stayGeocoder(RouteProperties properties) {
        StayGeocoder seeded = new SeededStayGeocoder();
        RouteProperties.Geocode geocode = properties.geocode();
        if (!geocode.enabled()) {
            return seeded;
        }
        return new CompositeStayGeocoder(
                seeded,
                new NominatimStayGeocoder(geocode.nominatimUrl(), geocode.timeout()));
    }
}
