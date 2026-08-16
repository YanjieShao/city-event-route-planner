package com.cityroute.plan.service;

import com.cityroute.common.config.RouteProperties;
import com.cityroute.common.error.BusinessException;
import com.cityroute.common.error.ErrorCode;
import com.cityroute.place.domain.EventOccurrence;
import com.cityroute.place.domain.Place;
import com.cityroute.place.domain.PlaceCategory;
import com.cityroute.place.repository.EventOccurrenceRepository;
import com.cityroute.place.repository.PlaceRepository;
import com.cityroute.plan.explain.ItineraryExplainer;
import com.cityroute.plan.solver.GeoPoint;
import com.cityroute.plan.solver.InfeasiblePlanException;
import com.cityroute.plan.solver.ItineraryPlan;
import com.cityroute.plan.solver.ItinerarySolver;
import com.cityroute.plan.solver.OptimizationMode;
import com.cityroute.plan.solver.PlanRequest;
import com.cityroute.plan.solver.StopCandidate;
import com.cityroute.plan.solver.TimeWindow;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class PlanService {

    private final PlaceRepository places;
    private final EventOccurrenceRepository events;
    private final ItinerarySolver solver;
    private final ItineraryExplainer explainer;
    private final RouteProperties properties;

    public PlanService(PlaceRepository places,
                       EventOccurrenceRepository events,
                       ItinerarySolver solver,
                       ItineraryExplainer explainer,
                       RouteProperties properties) {
        this.places = places;
        this.events = events;
        this.solver = solver;
        this.explainer = explainer;
        this.properties = properties;
    }

    @Transactional(readOnly = true)
    public PlanResult plan(PlanCommand command) {
        if (!command.startAt().isBefore(command.latestReturnAt())) {
            throw new BusinessException(ErrorCode.ITINERARY_INFEASIBLE,
                    "Start must be before the latest return time");
        }
        GeoPoint origin = command.origin() == null ? GeoPoint.GRAFTON_STREET : command.origin();
        int maxLeg = command.maxLegWalkMinutes() > 0
                ? command.maxLegWalkMinutes()
                : properties.walking().maxLegMinutes();
        List<StopCandidate> candidates = resolveCandidates(command);
        try {
            ItineraryPlan plan = solver.solve(new PlanRequest(
                    origin,
                    command.startAt(),
                    command.latestReturnAt(),
                    candidates,
                    command.preferredCategories(),
                    maxLeg,
                    command.mode()));
            return new PlanResult(plan, explainer.explain(plan));
        } catch (InfeasiblePlanException ex) {
            throw new BusinessException(ErrorCode.ITINERARY_INFEASIBLE, ex.getMessage());
        }
    }

    private List<StopCandidate> resolveCandidates(PlanCommand command) {
        ZoneId zone = ZoneId.of(properties.timezone());
        LocalDate day = LocalDate.ofInstant(command.startAt(), zone);
        List<Place> allPlaces = places.findAllWithHours();
        List<EventOccurrence> allEvents = events.findAllWithPlace();
        if (command.candidateIds().isEmpty()) {
            List<StopCandidate> auto = new ArrayList<>();
            Set<PlaceCategory> preferred = command.preferredCategories();
            for (Place place : allPlaces) {
                if (preferred.isEmpty() || preferred.contains(place.getCategory())) {
                    toPlaceCandidate(place, day, zone, command.stayOverrides()).ifPresent(auto::add);
                }
            }
            for (EventOccurrence event : allEvents) {
                if (event.occursOn(day, zone)
                        && (preferred.isEmpty() || preferred.contains(event.getCategory()))) {
                    auto.add(toEventCandidate(event, command.stayOverrides()));
                }
            }
            return auto;
        }
        List<StopCandidate> selected = new ArrayList<>();
        Set<String> wanted = new HashSet<>(command.candidateIds());
        for (Place place : allPlaces) {
            if (wanted.remove(place.catalogId())) {
                selected.add(toPlaceCandidateAlways(place, day, zone, command.stayOverrides()));
            }
        }
        for (EventOccurrence event : allEvents) {
            if (wanted.remove(event.catalogId())) {
                selected.add(toEventCandidate(event, command.stayOverrides()));
            }
        }
        if (!wanted.isEmpty()) {
            throw new BusinessException(ErrorCode.CATALOG_ITEM_NOT_FOUND,
                    "Unknown catalog ids: " + String.join(", ", wanted));
        }
        return selected;
    }

    private java.util.Optional<StopCandidate> toPlaceCandidate(Place place,
                                                               LocalDate day,
                                                               ZoneId zone,
                                                               Map<String, Integer> stayOverrides) {
        if (place.hoursOn(day).isEmpty()) {
            return java.util.Optional.empty();
        }
        return java.util.Optional.of(toPlaceCandidateAlways(place, day, zone, stayOverrides));
    }

    private StopCandidate toPlaceCandidateAlways(Place place,
                                                 LocalDate day,
                                                 ZoneId zone,
                                                 Map<String, Integer> stayOverrides) {
        List<TimeWindow> windows = place.hoursOn(day)
                .map(hours -> List.of(new TimeWindow(
                        zoned(day, hours.opensAt(), zone),
                        zoned(day, hours.closesAt(), zone))))
                .orElse(List.of());
        int stay = stayOverrides.getOrDefault(place.catalogId(), place.getStayMinutes());
        return new StopCandidate(
                place.catalogId(),
                place.getName(),
                place.getCategory(),
                place.locationKey(),
                new GeoPoint(place.getLat(), place.getLng()),
                Duration.ofMinutes(stay),
                place.getPriority(),
                windows);
    }

    private StopCandidate toEventCandidate(EventOccurrence event, Map<String, Integer> stayOverrides) {
        int stay = stayOverrides.getOrDefault(event.catalogId(), event.getStayMinutes());
        return new StopCandidate(
                event.catalogId(),
                event.getName(),
                event.getCategory(),
                event.locationKey(),
                new GeoPoint(event.getLat(), event.getLng()),
                Duration.ofMinutes(stay),
                event.getPriority(),
                List.of(new TimeWindow(event.getStartsAt(), event.getEndsAt())));
    }

    private static Instant zoned(LocalDate day, LocalTime time, ZoneId zone) {
        LocalTime capped = time.equals(LocalTime.MIDNIGHT) ? LocalTime.of(0, 0) : time;
        if (time.equals(LocalTime.parse("23:59"))) {
            return ZonedDateTime.of(day, LocalTime.of(23, 59), zone).toInstant();
        }
        return ZonedDateTime.of(day, capped, zone).toInstant();
    }

    public record PlanCommand(
            GeoPoint origin,
            Instant startAt,
            Instant latestReturnAt,
            List<String> candidateIds,
            Set<PlaceCategory> preferredCategories,
            int maxLegWalkMinutes,
            Map<String, Integer> stayOverrides,
            OptimizationMode mode
    ) {
        public PlanCommand {
            if (mode == null) {
                mode = OptimizationMode.PRIORITY_FIRST;
            }
        }
    }

    public record PlanResult(ItineraryPlan plan, ItineraryExplainer.Explanation explanation) {
    }
}
