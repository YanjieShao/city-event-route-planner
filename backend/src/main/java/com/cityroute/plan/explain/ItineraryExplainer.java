package com.cityroute.plan.explain;

import com.cityroute.plan.solver.ItineraryPlan;

public interface ItineraryExplainer {

    Explanation explain(ItineraryPlan plan);

    record Explanation(String content, String generatedBy) {
    }
}
