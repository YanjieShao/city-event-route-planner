package com.cityroute.plan.web;

import com.cityroute.place.domain.PlaceCategory;
import com.cityroute.plan.explain.ItineraryExplainer;
import com.cityroute.plan.service.PlanService;
import com.cityroute.plan.solver.GeoPoint;
import com.cityroute.plan.solver.ItineraryPlan;
import com.cityroute.plan.solver.OptimizationMode;
import com.cityroute.plan.solver.PlannedStop;
import com.cityroute.plan.solver.SkippedStop;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/plans")
public class PlanController {

    private final PlanService plans;

    public PlanController(PlanService plans) {
        this.plans = plans;
    }

    @PostMapping
    public PlanResponse create(@Valid @RequestBody PlanRequestBody body) {
        PlanService.PlanResult result = plans.plan(new PlanService.PlanCommand(
                body.origin() == null ? GeoPoint.GRAFTON_STREET : new GeoPoint(body.origin().lat(), body.origin().lng()),
                body.startAt(),
                body.latestReturnAt(),
                body.candidateIds() == null ? List.of() : body.candidateIds(),
                body.preferredCategories() == null ? Set.of() : body.preferredCategories(),
                body.maxLegWalkMinutes() == null ? 0 : body.maxLegWalkMinutes(),
                body.stayOverrides() == null ? Map.of() : body.stayOverrides(),
                body.mode()));
        return PlanResponse.from(result.plan(), result.explanation());
    }

    public record LatLng(double lat, double lng) {
    }

    public record PlanRequestBody(
            LatLng origin,
            @NotNull Instant startAt,
            @NotNull Instant latestReturnAt,
            List<String> candidateIds,
            Set<PlaceCategory> preferredCategories,
            Integer maxLegWalkMinutes,
            Map<String, Integer> stayOverrides,
            OptimizationMode mode
    ) {
    }

    public record PlanResponse(
            LatLng origin,
            Instant startAt,
            Instant latestReturnAt,
            OptimizationMode mode,
            int score,
            int totalWalkMinutes,
            List<StopJson> stops,
            List<SkipJson> skipped,
            String explanation,
            String generatedBy
    ) {
        static PlanResponse from(ItineraryPlan plan, ItineraryExplainer.Explanation explanation) {
            return new PlanResponse(
                    new LatLng(plan.origin().lat(), plan.origin().lng()),
                    plan.startAt(),
                    plan.latestReturnAt(),
                    plan.mode(),
                    plan.score(),
                    plan.totalWalkMinutes(),
                    plan.stops().stream().map(StopJson::from).toList(),
                    plan.skipped().stream().map(SkipJson::from).toList(),
                    explanation.content(),
                    explanation.generatedBy());
        }
    }

    public record StopJson(
            String candidateId,
            String name,
            double lat,
            double lng,
            Instant arriveAt,
            Instant departAt,
            int walkMinutes,
            int waitMinutes,
            int stayMinutes
    ) {
        static StopJson from(PlannedStop stop) {
            return new StopJson(stop.candidateId(), stop.name(), stop.point().lat(), stop.point().lng(),
                    stop.arriveAt(), stop.departAt(), stop.walkMinutes(), stop.waitMinutes(), stop.stayMinutes());
        }
    }

    public record SkipJson(String candidateId, String name, String reason, String detail) {
        static SkipJson from(SkippedStop skip) {
            return new SkipJson(skip.candidateId(), skip.name(), skip.reason().name(), skip.detail());
        }
    }
}
