package com.cityroute.plan.solver;

import java.time.Duration;

public record TravelEstimate(TravelMode mode, Duration duration) {

    public int minutes() {
        return (int) Math.max(0, duration.toMinutes());
    }
}
