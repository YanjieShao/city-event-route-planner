package com.cityroute.plan.web;

import com.cityroute.place.domain.City;
import com.cityroute.place.domain.PlaceCategory;
import com.cityroute.plan.explain.ItineraryExplainer;
import com.cityroute.plan.service.PlanService;
import com.cityroute.plan.solver.DayPlan;
import com.cityroute.plan.solver.GeoPoint;
import com.cityroute.plan.solver.OptimizationMode;
import com.cityroute.plan.solver.PlannedStop;
import com.cityroute.plan.solver.SkippedStop;
import com.cityroute.plan.solver.TripPlan;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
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
        PlanService.PlanResult result = plans.plan(toCommand(body));
        String originName = body.originName() == null || body.originName().isBlank()
                ? result.trip().city().originName()
                : body.originName().trim();
        return PlanResponse.from(result.trip(), result.explanation(), originName);
    }

    public static PlanService.PlanCommand toCommand(PlanRequestBody body) {
        GeoPoint origin = body.origin() == null ? null : new GeoPoint(body.origin().lat(), body.origin().lng());
        return new PlanService.PlanCommand(
                body.city(),
                origin,
                body.startAt(),
                body.latestReturnAt(),
                body.startDate(),
                body.dayCount() == null ? 1 : body.dayCount(),
                body.windowStart(),
                body.windowEnd(),
                body.candidateIds() == null ? List.of() : body.candidateIds(),
                body.mustSeeIds() == null ? List.of() : body.mustSeeIds(),
                body.preferredCategories() == null ? Set.of() : body.preferredCategories(),
                body.maxLegWalkMinutes() == null ? 0 : body.maxLegWalkMinutes(),
                body.stayOverrides() == null ? Map.of() : body.stayOverrides(),
                body.mode(),
                body.includeBreaks() == null
                        ? body.mustSeeIds() != null && !body.mustSeeIds().isEmpty()
                        : body.includeBreaks(),
                Boolean.TRUE.equals(body.rankingSpareHours()),
                Boolean.TRUE.equals(body.frontLoadFill()),
                body.originName());
    }

    public record LatLng(double lat, double lng) {
    }

    public record PlanRequestBody(
            City city,
            LatLng origin,
            Instant startAt,
            Instant latestReturnAt,
            LocalDate startDate,
            @Min(1) @Max(5) Integer dayCount,
            LocalTime windowStart,
            LocalTime windowEnd,
            List<String> candidateIds,
            List<String> mustSeeIds,
            Set<PlaceCategory> preferredCategories,
            Integer maxLegWalkMinutes,
            Map<String, Integer> stayOverrides,
            OptimizationMode mode,
            Boolean includeBreaks,
            Boolean rankingSpareHours,
            Boolean frontLoadFill,
            String originName
    ) {
    }

    public record PlanResponse(
            City city,
            LatLng origin,
            LocalDate startDate,
            int dayCount,
            Instant startAt,
            Instant latestReturnAt,
            OptimizationMode mode,
            int score,
            int totalWalkMinutes,
            List<DayJson> days,
            List<StopJson> stops,
            List<SkipJson> skipped,
            String explanation,
            String generatedBy,
            List<String> hints,
            String originName
    ) {
        static PlanResponse from(TripPlan trip, ItineraryExplainer.Explanation explanation, String originName) {
            List<DayJson> days = trip.days().stream().map(DayJson::from).toList();
            List<StopJson> flat = trip.days().stream()
                    .flatMap(day -> day.stops().stream().map(StopJson::from))
                    .toList();
            Instant start = trip.days().isEmpty() ? null : trip.days().getFirst().startAt();
            Instant end = trip.days().isEmpty() ? null : trip.days().getLast().latestReturnAt();
            return new PlanResponse(
                    trip.city(),
                    new LatLng(trip.origin().lat(), trip.origin().lng()),
                    trip.startDate(),
                    trip.dayCount(),
                    start,
                    end,
                    trip.mode(),
                    trip.score(),
                    trip.totalWalkMinutes(),
                    days,
                    flat,
                    trip.skipped().stream().map(SkipJson::from).toList(),
                    explanation.content(),
                    explanation.generatedBy(),
                    trip.hints(),
                    originName);
        }
    }

    public record DayJson(
            int dayIndex,
            LocalDate date,
            Instant startAt,
            Instant latestReturnAt,
            int score,
            int walkMinutes,
            List<StopJson> stops
    ) {
        static DayJson from(DayPlan day) {
            return new DayJson(day.dayIndex(), day.date(), day.startAt(), day.latestReturnAt(),
                    day.score(), day.walkMinutes(), day.stops().stream().map(StopJson::from).toList());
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
            int stayMinutes,
            String category,
            String travelMode,
            String description,
            String includeReason,
            String includeDetail
    ) {
        static StopJson from(PlannedStop stop) {
            return new StopJson(stop.candidateId(), stop.name(), stop.point().lat(), stop.point().lng(),
                    stop.arriveAt(), stop.departAt(), stop.walkMinutes(), stop.waitMinutes(), stop.stayMinutes(),
                    stop.category() == null ? null : stop.category().name(),
                    stop.travelMode() == null ? "WALK" : stop.travelMode().name(),
                    stop.description(),
                    stop.includeReason() == null ? null : stop.includeReason().name(),
                    stop.includeDetail());
        }
    }

    public record SkipJson(
            String candidateId,
            String name,
            String reason,
            String detail,
            PlaceCategory category
    ) {
        static SkipJson from(SkippedStop skip) {
            return new SkipJson(skip.candidateId(), skip.name(), skip.reason().name(), skip.detail(), skip.category());
        }
    }
}
