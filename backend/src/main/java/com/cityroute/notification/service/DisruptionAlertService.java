package com.cityroute.notification.service;

import com.cityroute.itinerary.domain.SavedItinerary;
import com.cityroute.itinerary.domain.SavedStop;
import com.cityroute.itinerary.repository.SavedItineraryRepository;
import com.cityroute.notification.copy.AlertCopy;
import com.cityroute.notification.copy.AlertCopyWriter;
import com.cityroute.notification.domain.Disruption;
import com.cityroute.notification.domain.UserNotification;
import com.cityroute.notification.impact.DisruptionImpact;
import com.cityroute.notification.impact.DisruptionMatcher;
import com.cityroute.notification.impact.VisitedStop;
import com.cityroute.notification.repository.DisruptionRepository;
import com.cityroute.notification.repository.UserNotificationRepository;
import com.cityroute.notification.sms.SmsGateway;
import com.cityroute.place.domain.Area;
import com.cityroute.place.domain.City;
import com.cityroute.place.domain.EventOccurrence;
import com.cityroute.place.domain.Place;
import com.cityroute.place.repository.EventOccurrenceRepository;
import com.cityroute.place.repository.PlaceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class DisruptionAlertService {

    public static final String DEMO_PHONE = "+353870000001";

    private static final Logger log = LoggerFactory.getLogger(DisruptionAlertService.class);

    private final DisruptionRepository disruptions;
    private final UserNotificationRepository notifications;
    private final PlaceRepository places;
    private final EventOccurrenceRepository events;
    private final SavedItineraryRepository itineraries;
    private final DisruptionMatcher matcher = new DisruptionMatcher();
    private final AlertCopyWriter copyWriter;
    private final SmsGateway sms;
    private final Clock clock;

    public DisruptionAlertService(DisruptionRepository disruptions,
                                  UserNotificationRepository notifications,
                                  PlaceRepository places,
                                  EventOccurrenceRepository events,
                                  SavedItineraryRepository itineraries,
                                  AlertCopyWriter copyWriter,
                                  SmsGateway sms,
                                  Clock clock) {
        this.disruptions = disruptions;
        this.notifications = notifications;
        this.places = places;
        this.events = events;
        this.itineraries = itineraries;
        this.copyWriter = copyWriter;
        this.sms = sms;
        this.clock = clock;
    }

    @Transactional
    public int notifyFor(SavedItinerary itinerary) {
        List<Disruption> active = disruptions.findByStartsAtLessThanAndEndsAtGreaterThan(
                itinerary.getLatestReturnAt(), itinerary.getStartAt());
        List<Disruption> inCity = active.stream()
                .filter(item -> item.getCity() == null || item.getCity() == itinerary.getCity())
                .toList();
        List<VisitedStop> stops = visited(itinerary);
        List<DisruptionImpact> hits = matcher.match(
                itinerary.getStartAt(),
                itinerary.getLatestReturnAt(),
                stops,
                inCity.stream().map(Disruption::toFact).toList());
        int written = 0;
        for (DisruptionImpact hit : hits) {
            if (write(itinerary, findEntity(inCity, hit.disruption().key()), hit)) {
                written++;
            }
        }
        return written;
    }

    @Transactional(readOnly = true)
    public List<TripHit> tripsHit(Long userId, City city, Disruption disruption) {
        if (userId == null) {
            return List.of();
        }
        List<TripHit> hits = new ArrayList<>();
        for (SavedItinerary trip : itineraries.findByUserIdWithStops(userId)) {
            if (trip.getCity() != city) {
                continue;
            }
            List<DisruptionImpact> matched = matcher.match(
                    trip.getStartAt(),
                    trip.getLatestReturnAt(),
                    visited(trip),
                    List.of(disruption.toFact()));
            if (!matched.isEmpty()) {
                hits.add(new TripHit(trip.getId(), trip.getTitle()));
            }
        }
        return hits;
    }

    public record TripHit(Long id, String title) {
    }

    private boolean write(SavedItinerary itinerary, Disruption disruption, DisruptionImpact hit) {
        Long userId = itinerary.getUser().getId();
        String destination = destination(itinerary);
        String dedupe = userId + ":" + itinerary.getId() + ":" + disruption.getPublicKey() + ":SMS";
        if (notifications.existsByDedupeKey(dedupe)) {
            return false;
        }
        AlertCopy copy = copyWriter.write(itinerary.getTitle(), itinerary.getStartAt(), destination, hit,
                itinerary.getCity().zone());
        UserNotification row = new UserNotification();
        row.setUserId(userId);
        row.setItineraryId(itinerary.getId());
        row.setDisruptionId(disruption.getId());
        row.setType(hit.disruption().type().name());
        row.setChannel("SMS");
        row.setTitle(copy.title());
        row.setBody(copy.body());
        row.setPayloadJson("{\"extraWalkMinutes\":" + hit.extraWalkMinutes()
                + ",\"stops\":" + hit.affectedStops().size()
                + ",\"city\":\"" + itinerary.getCity().name() + "\""
                + ",\"itineraryTitle\":\"" + jsonEscape(itinerary.getTitle()) + "\"}");
        row.setGeneratedBy(copy.generatedBy());
        row.setDedupeKey(dedupe);
        row.setCreatedAt(Instant.now(clock));
        try {
            notifications.save(row);
        } catch (DataIntegrityViolationException duplicate) {
            log.debug("Skipped duplicate alert {}", dedupe);
            return false;
        }
        sms.send(destination, copy.body());
        return true;
    }

    private static String destination(SavedItinerary itinerary) {
        String phone = itinerary.getUser().getPhone();
        return phone == null || phone.isBlank() ? DEMO_PHONE : phone;
    }

    private static Disruption findEntity(List<Disruption> active, String key) {
        return active.stream()
                .filter(item -> item.getPublicKey().equals(key))
                .findFirst()
                .orElseThrow();
    }

    private List<VisitedStop> visited(SavedItinerary itinerary) {
        List<VisitedStop> stops = new ArrayList<>();
        for (SavedStop stop : itinerary.getStops()) {
            Area area = resolveArea(stop.getCandidateId());
            if (area != null) {
                boolean transit = "TRANSIT".equals(stop.getTravelMode());
                stops.add(new VisitedStop(stop.getCandidateId(), stop.getName(), area, transit));
            }
        }
        return stops;
    }

    private Area resolveArea(String candidateId) {
        try {
            if (candidateId.startsWith("place:")) {
                return places.findById(Long.parseLong(candidateId.substring(6)))
                        .map(Place::getArea)
                        .orElse(null);
            }
            if (candidateId.startsWith("event:")) {
                return events.findById(Long.parseLong(candidateId.substring(6)))
                        .map(EventOccurrence::getArea)
                        .orElse(null);
            }
        } catch (NumberFormatException ignored) {
            return null;
        }
        return null;
    }

    private static String jsonEscape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
