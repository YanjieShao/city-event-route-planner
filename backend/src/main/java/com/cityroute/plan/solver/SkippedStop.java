package com.cityroute.plan.solver;

public record SkippedStop(
        String candidateId,
        String name,
        SkipReason reason,
        String detail
) {
}
