package com.cityroute.itinerary.web;

import com.cityroute.itinerary.domain.SavedItinerary;
import com.cityroute.itinerary.domain.SavedSkip;
import com.cityroute.itinerary.domain.SavedStop;
import com.cityroute.itinerary.service.ItineraryService;
import com.cityroute.place.domain.City;
import com.cityroute.place.domain.PlaceCategory;
import com.cityroute.plan.solver.OptimizationMode;
import com.cityroute.plan.web.PlanController;
import com.cityroute.plan.web.PlanController.LatLng;
import com.cityroute.plan.web.PlanController.PlanRequestBody;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/api/itineraries")
public class ItineraryController {

    private final ItineraryService itineraries;

    public ItineraryController(ItineraryService itineraries) {
        this.itineraries = itineraries;
    }

    @GetMapping
    public List<ItineraryResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return itineraries.list(userId(jwt)).stream().map(ItineraryResponse::summary).toList();
    }

    @GetMapping("/{id}")
    public ItineraryResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return ItineraryResponse.detail(itineraries.get(userId(jwt), id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ItineraryResponse save(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody SaveRequest request) {
        return ItineraryResponse.detail(itineraries.save(userId(jwt), request.title(), PlanController.toCommand(request.plan())));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        itineraries.delete(userId(jwt), id);
    }

    private static Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }

    public record SaveRequest(
            @NotBlank @Size(max = 200) String title,
            @Valid PlanRequestBody plan
    ) {
    }

    public record ItineraryResponse(
            Long id,
            String title,
            String status,
            City city,
            LatLng origin,
            String originName,
            Instant startAt,
            Instant latestReturnAt,
            int dayCount,
            OptimizationMode mode,
            int score,
            int walkMinutes,
            String explanation,
            String generatedBy,
            Instant createdAt,
            List<DayJson> days,
            List<StopJson> stops,
            List<SkipJson> skipped
    ) {
        static ItineraryResponse summary(SavedItinerary saved) {
            return from(saved, false);
        }

        static ItineraryResponse detail(SavedItinerary saved) {
            return from(saved, true);
        }

        private static ItineraryResponse from(SavedItinerary saved, boolean withSkips) {
            List<StopJson> stops = saved.getStops().stream()
                    .sorted(Comparator.comparingInt(SavedStop::getDayIndex).thenComparingInt(SavedStop::getSeq))
                    .map(StopJson::from)
                    .toList();
            return new ItineraryResponse(
                    saved.getId(), saved.getTitle(), saved.getStatus().name(),
                    saved.getCity(),
                    new LatLng(saved.getOriginLat(), saved.getOriginLng()),
                    saved.getOriginName(),
                    saved.getStartAt(), saved.getLatestReturnAt(), saved.getDayCount(),
                    saved.getOptimizationMode(),
                    saved.getScore(), saved.getWalkMinutes(),
                    saved.getExplanation(), saved.getGeneratedBy(), saved.getCreatedAt(),
                    DayJson.group(stops),
                    stops,
                    withSkips ? saved.getSkips().stream().map(SkipJson::from).toList() : List.of());
        }
    }

    public record DayJson(int dayIndex, List<StopJson> stops) {
        static List<DayJson> group(List<StopJson> stops) {
            return stops.stream()
                    .map(StopJson::dayIndex)
                    .distinct()
                    .sorted()
                    .map(index -> new DayJson(index, stops.stream().filter(stop -> stop.dayIndex() == index).toList()))
                    .toList();
        }
    }

    public record StopJson(
            int dayIndex,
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
        static StopJson from(SavedStop stop) {
            return new StopJson(stop.getDayIndex(), stop.getCandidateId(), stop.getName(), stop.getLat(), stop.getLng(),
                    stop.getArriveAt(), stop.getDepartAt(), stop.getWalkMinutes(), stop.getWaitMinutes(),
                    stop.getStayMinutes(),
                    stop.getCategory(),
                    stop.getTravelMode(),
                    stop.getDescription(),
                    stop.getIncludeReason(),
                    stop.getIncludeDetail());
        }
    }

    public record SkipJson(String candidateId, String name, String reason, String detail, PlaceCategory category) {
        static SkipJson from(SavedSkip skip) {
            PlaceCategory category = null;
            if (skip.getCategory() != null && !skip.getCategory().isBlank()) {
                try {
                    category = PlaceCategory.valueOf(skip.getCategory());
                } catch (IllegalArgumentException ignored) {
                    category = null;
                }
            }
            return new SkipJson(skip.getCandidateId(), skip.getName(), skip.getReason(), skip.getDetail(), category);
        }
    }
}
