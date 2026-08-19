package com.cityroute.plan.solver;

/**
 * Why a stop is on the day. Shown to the traveller; skip reasons stay
 * in the payload for tests but are not the main UI copy.
 */
public enum IncludeReason {
    USER_PICKED,
    CITY_RANKING,
    LEFTOVER_FILL,
    BREAK,
    LUNCH,
    CLOSING_SOON
}
