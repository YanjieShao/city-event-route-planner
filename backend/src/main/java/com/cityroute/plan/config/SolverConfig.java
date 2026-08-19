package com.cityroute.plan.config;

import com.cityroute.common.config.RouteProperties;
import com.cityroute.plan.solver.ItinerarySolver;
import com.cityroute.plan.solver.MixedTransitEstimator;
import com.cityroute.plan.solver.TravelTimeEstimator;
import com.cityroute.plan.solver.WalkingHaversineEstimator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SolverConfig {

    @Bean
    public TravelTimeEstimator travelTimeEstimator(RouteProperties properties) {
        return new MixedTransitEstimator(new WalkingHaversineEstimator(properties.walking().kmPerHour()));
    }

    @Bean
    public ItinerarySolver itinerarySolver(TravelTimeEstimator travelTimeEstimator) {
        return new ItinerarySolver(travelTimeEstimator);
    }
}
