package com.cityroute.plan.service;

import com.cityroute.common.config.RouteProperties;
import com.cityroute.common.error.BusinessException;
import com.cityroute.common.error.ErrorCode;
import com.cityroute.place.domain.City;
import com.cityroute.place.domain.EventOccurrence;
import com.cityroute.place.domain.Place;
import com.cityroute.place.domain.PlaceCategory;
import com.cityroute.place.repository.EventOccurrenceRepository;
import com.cityroute.place.repository.PlaceRepository;
import com.cityroute.plan.explain.ItineraryExplainer;
import com.cityroute.plan.solver.DayPlan;
import com.cityroute.plan.solver.GeoPoint;
import com.cityroute.plan.solver.IncludeReason;
import com.cityroute.plan.solver.InfeasiblePlanException;
import com.cityroute.plan.solver.ItinerarySolver;
import com.cityroute.plan.solver.MultiDayPlanner;
import com.cityroute.plan.solver.OptimizationMode;
import com.cityroute.plan.solver.PlannedStop;
import com.cityroute.plan.solver.StopCandidate;
import com.cityroute.plan.solver.TimeWindow;
import com.cityroute.plan.solver.TripPlan;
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
    private final MultiDayPlanner planner;
    private final RouteProperties properties;

    public PlanService(PlaceRepository places,
                       EventOccurrenceRepository events,
                       ItinerarySolver solver,
                       RouteProperties properties) {
        this.places = places;
        this.events = events;
        this.planner = new MultiDayPlanner(solver);
        this.properties = properties;
    }

    @Transactional(readOnly = true)
    public PlanResult plan(PlanCommand command) {
        City city = command.city() == null ? City.DUBLIN : command.city();
        ZoneId zone = city.zone();
        int dayCount = command.dayCount() < 1 ? 1 : Math.min(command.dayCount(), 5);
        LocalDate startDate;
        LocalTime windowStart;
        LocalTime windowEnd;
        if (command.startDate() != null) {
            startDate = command.startDate();
            windowStart = command.windowStart() == null ? LocalTime.of(9, 0) : command.windowStart();
            windowEnd = command.windowEnd() == null ? LocalTime.of(18, 0) : command.windowEnd();
        } else {
            if (command.startAt() == null || command.latestReturnAt() == null) {
                throw new BusinessException(ErrorCode.ITINERARY_INFEASIBLE,
                        "Provide a start date or a start and return time");
            }
            startDate = LocalDate.ofInstant(command.startAt(), zone);
            windowStart = LocalTime.ofInstant(command.startAt(), zone);
            windowEnd = LocalTime.ofInstant(command.latestReturnAt(), zone);
            dayCount = 1;
        }
        if (!windowStart.isBefore(windowEnd)) {
            throw new BusinessException(ErrorCode.ITINERARY_INFEASIBLE,
                    "Each day's start must be before the latest return");
        }
        Set<PlaceCategory> preferred = new HashSet<>(command.preferredCategories());
        GeoPoint origin = command.origin() == null ? city.origin() : command.origin();
        int maxLeg = command.maxLegWalkMinutes() > 0
                ? command.maxLegWalkMinutes()
                : properties.walking().maxLegMinutes();
        List<MultiDayPlanner.DayWindow> days = new ArrayList<>();
        for (int i = 0; i < dayCount; i++) {
            LocalDate date = startDate.plusDays(i);
            Instant startAt = ZonedDateTime.of(date, windowStart, zone).toInstant();
            Instant latestReturn = ZonedDateTime.of(date, windowEnd, zone).toInstant();
            days.add(new MultiDayPlanner.DayWindow(
                    date, startAt, latestReturn,
                    resolveCandidates(command, city, date, zone)));
        }
        try {
            TripPlan trip = planner.plan(new MultiDayPlanner.TripRequest(
                    city,
                    origin,
                    dayCount,
                    preferred,
                    maxLeg,
                    command.mode(),
                    new HashSet<>(command.mustSeeIds()),
                    days,
                    command.includeBreaks(),
                    command.rankingSpareHours(),
                    command.frontLoadFill()));
            return new PlanResult(annotate(trip, command, windowStart.getHour() >= 11 && windowStart.getHour() < 14), summarise(trip));
        } catch (InfeasiblePlanException ex) {
            throw new BusinessException(ErrorCode.ITINERARY_INFEASIBLE, ex.getMessage());
        }
    }

    private List<StopCandidate> resolveCandidates(PlanCommand command,
                                                  City city,
                                                  LocalDate day,
                                                  ZoneId zone) {
        List<Place> cityPlaces = places.findWithHoursByCity(city);
        List<EventOccurrence> cityEvents = events.findByCity(city);
        List<String> poolIds = command.candidateIds();
        Set<String> wanted = poolIds == null || poolIds.isEmpty() ? Set.of() : new HashSet<>(poolIds);
        List<StopCandidate> resolved = new ArrayList<>();
        for (Place place : cityPlaces) {
            if (!wanted.isEmpty()
                    && !wanted.contains(place.catalogId())
                    && !(command.includeBreaks() && isBreak(place.getCategory()))) {
                continue;
            }
            resolved.add(toPlaceCandidateAlways(place, day, zone, command.stayOverrides()));
        }
        Set<String> visit = new HashSet<>(command.mustSeeIds());
        for (EventOccurrence event : cityEvents) {
            boolean onList = visit.contains(event.catalogId());
            if (!onList && !event.occursOn(day, zone) && !event.isRepeatsDaily()) {
                continue;
            }
            if (!wanted.isEmpty() && !wanted.contains(event.catalogId())) {
                continue;
            }
            resolved.add(toEventCandidateOn(event, day, zone, command.stayOverrides()));
        }
        return resolved;
    }

    private static boolean isBreak(PlaceCategory category) {
        return category == PlaceCategory.CAFE
                || category == PlaceCategory.FOOD
                || category == PlaceCategory.PUB;
    }

    private static ItineraryExplainer.Explanation summarise(TripPlan trip) {
        int stops = trip.days().stream().mapToInt(day -> day.stops().size()).sum();
        String span = trip.dayCount() == 1 ? "1 day" : trip.dayCount() + " days";
        return new ItineraryExplainer.Explanation(
                trip.city().displayName() + " · " + span + " · " + stops + " stops · "
                        + trip.totalWalkMinutes() + " min on the way · " + trip.mode().label() + ".",
                "TEMPLATE");
    }

    private static TripPlan annotate(TripPlan trip, PlanCommand command, boolean lunch) {
        Set<String> visit = new HashSet<>(command.mustSeeIds());
        Set<PlaceCategory> preferred = command.preferredCategories();
        List<DayPlan> days = new ArrayList<>();
        for (DayPlan day : trip.days()) {
            List<PlannedStop> stops = day.stops().stream()
                    .map(stop -> label(stop, visit, preferred, lunch, trip.city()))
                    .toList();
            days.add(new DayPlan(day.dayIndex(), day.date(), day.startAt(), day.latestReturnAt(),
                    day.score(), day.walkMinutes(), stops));
        }
        return new TripPlan(trip.city(), trip.origin(), trip.startDate(), trip.dayCount(),
                trip.mode(), trip.score(), trip.totalWalkMinutes(), days, trip.skipped(), trip.hints());
    }

    private static PlannedStop label(PlannedStop stop,
                                     Set<String> visit,
                                     Set<PlaceCategory> preferred,
                                     boolean lunch,
                                     City city) {
        if (visit.contains(stop.candidateId())) {
            return stop.withInclude(IncludeReason.USER_PICKED, "You added this to the visit list.");
        }
        PlaceCategory category = stop.category();
        if (category == PlaceCategory.CAFE || category == PlaceCategory.FOOD || category == PlaceCategory.PUB) {
            if (lunch && category != PlaceCategory.PUB) {
                return stop.withInclude(IncludeReason.LUNCH,
                        "The day starts around lunch, so a sit-down stop comes early.");
            }
            return stop.withInclude(IncludeReason.BREAK, "A café, meal, or pub between sights.");
        }
        if (preferred.contains(category)) {
            return stop.withInclude(IncludeReason.LEFTOVER_FILL,
                    "Fills leftover hours after the visit list.");
        }
        if (stop.includeReason() == IncludeReason.CLOSING_SOON || stop.includeReason() == IncludeReason.LUNCH) {
            return stop;
        }
        return stop.withInclude(IncludeReason.CITY_RANKING,
                "High on " + city.displayName() + "'s must-see ranking.");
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
                windows,
                place.getDescription());
    }

    private StopCandidate toEventCandidateOn(EventOccurrence event,
                                             LocalDate day,
                                             ZoneId zone,
                                             Map<String, Integer> stayOverrides) {
        int stay = stayOverrides.getOrDefault(event.catalogId(), event.getStayMinutes());
        LocalTime opens = LocalTime.ofInstant(event.getStartsAt(), zone);
        LocalTime closes = LocalTime.ofInstant(event.getEndsAt(), zone);
        Instant openAt = ZonedDateTime.of(day, opens, zone).toInstant();
        Instant closeAt = closes.isAfter(opens)
                ? ZonedDateTime.of(day, closes, zone).toInstant()
                : ZonedDateTime.of(day.plusDays(1), closes, zone).toInstant();
        return new StopCandidate(
                event.catalogId(),
                event.getName(),
                event.getCategory(),
                event.locationKey(),
                new GeoPoint(event.getLat(), event.getLng()),
                Duration.ofMinutes(stay),
                event.getPriority(),
                List.of(new TimeWindow(openAt, closeAt)),
                event.getDescription());
    }

    private static Instant zoned(LocalDate day, LocalTime time, ZoneId zone) {
        LocalTime capped = time.equals(LocalTime.MIDNIGHT) ? LocalTime.of(0, 0) : time;
        if (time.equals(LocalTime.parse("23:59"))) {
            return ZonedDateTime.of(day, LocalTime.of(23, 59), zone).toInstant();
        }
        return ZonedDateTime.of(day, capped, zone).toInstant();
    }

    public record PlanCommand(
            City city,
            GeoPoint origin,
            Instant startAt,
            Instant latestReturnAt,
            LocalDate startDate,
            int dayCount,
            LocalTime windowStart,
            LocalTime windowEnd,
            List<String> candidateIds,
            List<String> mustSeeIds,
            Set<PlaceCategory> preferredCategories,
            int maxLegWalkMinutes,
            Map<String, Integer> stayOverrides,
            OptimizationMode mode,
            boolean includeBreaks,
            boolean rankingSpareHours,
            boolean frontLoadFill,
            String originName
    ) {
        public PlanCommand {
            if (city == null) {
                city = City.DUBLIN;
            }
            if (dayCount < 1) {
                dayCount = 1;
            }
            if (candidateIds == null) {
                candidateIds = List.of();
            }
            if (mustSeeIds == null) {
                mustSeeIds = List.of();
            }
            if (preferredCategories == null) {
                preferredCategories = Set.of();
            }
            if (stayOverrides == null) {
                stayOverrides = Map.of();
            }
            if (mode == null) {
                mode = OptimizationMode.PRIORITY_FIRST;
            }
        }
    }

    public record PlanResult(TripPlan trip, ItineraryExplainer.Explanation explanation) {
    }
}
