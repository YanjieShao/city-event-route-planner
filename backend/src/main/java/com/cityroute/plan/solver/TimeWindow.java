package com.cityroute.plan.solver;

import java.time.Instant;

/**
 * Inclusive open, exclusive-enough close: the stay must finish at or before {@code close}.
 */
public record TimeWindow(Instant open, Instant close) {

    public TimeWindow {
        if (!open.isBefore(close)) {
            throw new IllegalArgumentException("Time window must open before it closes");
        }
    }
}
