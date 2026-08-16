package com.cityroute.plan.solver;

public enum SkipReason {
    CLOSED,
    STAY_PAST_CLOSE,
    TOO_FAR,
    CANNOT_RETURN,
    TIME_CONFLICT,
    LOWER_PRIORITY,
    DUPLICATE_LOCATION
}
