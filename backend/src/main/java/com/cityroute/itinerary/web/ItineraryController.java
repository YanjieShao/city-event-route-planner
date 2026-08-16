package com.cityroute.itinerary.web;

import com.cityroute.itinerary.domain.SavedItinerary;
import com.cityroute.itinerary.domain.SavedSkip;
import com.cityroute.itinerary.domain.SavedStop;
import com.cityroute.itinerary.service.ItineraryService;
import com.cityroute.plan.service.PlanService;
import com.cityroute.plan.solver.GeoPoint;
import com.cityroute.plan.solver.OptimizationMode;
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
import java.util.List;
import java.util.Map;
import java.util.Set;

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
        PlanRequestBody plan = request.plan();
        PlanService.PlanCommand command = new PlanService.PlanCommand(
                plan.origin() == null ? GeoPoint.GRAFTON_STREET : new GeoPoint(plan.origin().lat(), plan.origin().lng()),
                plan.startAt(),
                plan.latestReturnAt(),
                plan.candidateIds() == null ? List.of() : plan.candidateIds(),
                plan.preferredCategories() == null ? Set.of() : plan.preferredCategories(),
                plan.maxLegWalkMinutes() == null ? 0 : plan.maxLegWalkMinutes(),
                plan.stayOverrides() == null ? Map.of() : plan.stayOverrides(),
                plan.mode());
        return ItineraryResponse.detail(itineraries.save(userId(jwt), request.title(), command));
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
            LatLng origin,
            Instant startAt,
            Instant latestReturnAt,
            OptimizationMode mode,
            int score,
            int walkMinutes,
            String explanation,
            String generatedBy,
            Instant createdAt,
            List<StopJson> stops,
            List<SkipJson> skipped
    ) {
        static ItineraryResponse summary(SavedItinerary saved) {
            return new ItineraryResponse(
                    saved.getId(), saved.getTitle(), saved.getStatus().name(),
                    new LatLng(saved.getOriginLat(), saved.getOriginLng()),
                    saved.getStartAt(), saved.getLatestReturnAt(), saved.getOptimizationMode(),
                    saved.getScore(), saved.getWalkMinutes(),
                    saved.getExplanation(), saved.getGeneratedBy(), saved.getCreatedAt(),
                    saved.getStops().stream().map(StopJson::from).toList(),
                    List.of());
        }

        static ItineraryResponse detail(SavedItinerary saved) {
            return new ItineraryResponse(
                    saved.getId(), saved.getTitle(), saved.getStatus().name(),
                    new LatLng(saved.getOriginLat(), saved.getOriginLng()),
                    saved.getStartAt(), saved.getLatestReturnAt(), saved.getOptimizationMode(),
                    saved.getScore(), saved.getWalkMinutes(),
                    saved.getExplanation(), saved.getGeneratedBy(), saved.getCreatedAt(),
                    saved.getStops().stream().map(StopJson::from).toList(),
                    saved.getSkips().stream().map(SkipJson::from).toList());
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
        static StopJson from(SavedStop stop) {
            return new StopJson(stop.getCandidateId(), stop.getName(), stop.getLat(), stop.getLng(),
                    stop.getArriveAt(), stop.getDepartAt(), stop.getWalkMinutes(), stop.getWaitMinutes(),
                    stop.getStayMinutes());
        }
    }

    public record SkipJson(String candidateId, String name, String reason, String detail) {
        static SkipJson from(SavedSkip skip) {
            return new SkipJson(skip.getCandidateId(), skip.getName(), skip.getReason(), skip.getDetail());
        }
    }
}
