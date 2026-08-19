package com.cityroute.notification.web;

import com.cityroute.notification.domain.Disruption;
import com.cityroute.notification.repository.DisruptionRepository;
import com.cityroute.notification.service.DisruptionAlertService;
import com.cityroute.place.domain.City;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/disruptions")
public class DisruptionController {

    private final DisruptionRepository disruptions;
    private final DisruptionAlertService alerts;

    public DisruptionController(DisruptionRepository disruptions, DisruptionAlertService alerts) {
        this.disruptions = disruptions;
        this.alerts = alerts;
    }

    @GetMapping
    public List<DisruptionJson> list(@RequestParam City city, @AuthenticationPrincipal(errorOnInvalidType = false) Jwt jwt) {
        Long userId = jwt == null ? null : Long.valueOf(jwt.getSubject());
        return disruptions.findByCity(city).stream()
                .map(row -> DisruptionJson.from(row, alerts.tripsHit(userId, city, row)))
                .toList();
    }

    public record TripRef(Long id, String title) {
    }

    public record DisruptionJson(
            String publicKey,
            City city,
            String type,
            String area,
            String title,
            String detail,
            int extraWalkMinutes,
            Instant startsAt,
            Instant endsAt,
            List<TripRef> affectedTrips
    ) {
        static DisruptionJson from(Disruption row, List<DisruptionAlertService.TripHit> hits) {
            return new DisruptionJson(
                    row.getPublicKey(),
                    row.getCity(),
                    row.getType().name(),
                    row.getArea() == null ? null : row.getArea().name(),
                    row.getTitle(),
                    row.getDetail(),
                    row.getExtraWalkMinutes(),
                    row.getStartsAt(),
                    row.getEndsAt(),
                    hits.stream().map(hit -> new TripRef(hit.id(), hit.title())).toList());
        }
    }
}
