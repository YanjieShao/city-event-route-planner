package com.cityroute.place.seed;

import com.cityroute.common.config.RouteProperties;
import com.cityroute.place.domain.Area;
import com.cityroute.place.domain.EventOccurrence;
import com.cityroute.place.domain.Place;
import com.cityroute.place.domain.PlaceCategory;
import com.cityroute.place.repository.EventOccurrenceRepository;
import com.cityroute.place.repository.PlaceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Order(2)
public class DublinSeedRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DublinSeedRunner.class);

    private final RouteProperties properties;
    private final PlaceRepository places;
    private final EventOccurrenceRepository events;
    private final Clock clock;

    public DublinSeedRunner(RouteProperties properties,
                            PlaceRepository places,
                            EventOccurrenceRepository events,
                            Clock clock) {
        this.properties = properties;
        this.places = places;
        this.events = events;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!properties.seed().enabled()) {
            return;
        }
        if (places.count() == 0) {
            places.saveAll(DublinCatalog.places());
            log.info("Seeded {} Dublin places", places.count());
        }
        if (events.count() == 0) {
            events.saveAll(todaysEvents());
            log.info("Seeded {} events for today", events.count());
        }
    }

    private List<EventOccurrence> todaysEvents() {
        ZoneId zone = ZoneId.of(properties.timezone());
        LocalDate day = LocalDate.ofInstant(clock.instant(), zone);
        Map<String, Place> byName = places.findAll().stream()
                .collect(Collectors.toMap(Place::getName, Function.identity()));
        return List.of(
                event(byName.get("National Gallery of Ireland"), "Lunchtime talk at the National Gallery",
                        PlaceCategory.EXHIBITION, Area.GEORGIAN, day, zone, "13:00", "14:00", 60,
                        "0", true, 4, "A free curator talk in the Shaw Room."),
                event(byName.get("Trinity College"), "Trinity campus walking tour",
                        PlaceCategory.EVENT, Area.GRAFTON, day, zone, "11:00", "12:30", 90,
                        "12.00", false, 3, "Student-led tour of Front Square and College Park."),
                event(byName.get("The Palace Bar"), "Trad session at the Palace Bar",
                        PlaceCategory.EVENT, Area.TEMPLE_BAR, day, zone, "19:30", "21:30", 120,
                        "5.00", false, 4, "Fiddle and flute in the back room. Same building as the pub."),
                event(byName.get("Grand Canal Dock"), "Docklands lunch market",
                        PlaceCategory.FOOD, Area.DOCKLANDS, day, zone, "11:00", "16:00", 45,
                        "12.00", false, 3, "Street food around the basin."),
                event(byName.get("Grafton Street"), "Grafton Street buskers showcase",
                        PlaceCategory.EVENT, Area.GRAFTON, day, zone, "12:00", "12:45", 45,
                        "0", true, 2, "A timed slot so the solver has a midday clash to think about."),
                event(byName.get("Christ Church Cathedral"), "Evensong at Christ Church",
                        PlaceCategory.EVENT, Area.TEMPLE_BAR, day, zone, "17:00", "17:45", 45,
                        "0", true, 3, "Choir service; arrive before the start."),
                event(byName.get("IMMA"), "IMMA late opening",
                        PlaceCategory.EXHIBITION, Area.KILMAINHAM, day, zone, "18:00", "20:00", 90,
                        "0", true, 3, "Evening galleries at the Royal Hospital."),
                event(byName.get("Guinness Storehouse"), "Guinness after hours",
                        PlaceCategory.EVENT, Area.SMITHFIELD, day, zone, "18:00", "20:00", 90,
                        "35.00", false, 4, "A later Gravity Bar slot that collides with evening trad."),
                event(byName.get("Merrion Square Park"), "Merrion Square picnic concert",
                        PlaceCategory.EVENT, Area.GEORGIAN, day, zone, "15:00", "16:00", 60,
                        "0", true, 2, "Short outdoor set on the lawn."),
                event(byName.get("Phoenix Park Visitor Centre"), "Phoenix Park outdoor cinema",
                        PlaceCategory.EVENT, Area.PHOENIX_PARK, day, zone, "20:30", "22:30", 120,
                        "8.00", false, 2, "Too far and too late for a Grafton-centred day."),
                event(byName.get("Meeting House Square"), "Temple Bar food market",
                        PlaceCategory.FOOD, Area.TEMPLE_BAR, day, zone, "10:00", "15:00", 45,
                        "10.00", false, 3, "Produce stalls in Meeting House Square."),
                event(null, "Comedy at Laughter Lounge",
                        PlaceCategory.EVENT, Area.DOCKLANDS, day, zone, "20:00", "21:30", 90,
                        "22.00", false, 3, 53.3475, -6.2430,
                        "Stand-up on Eden Quay. Evening only."));
    }

    private EventOccurrence event(Place place, String name, PlaceCategory category, Area area,
                                  LocalDate day, ZoneId zone, String start, String end, int stay,
                                  String admission, boolean free, int priority, String description) {
        return event(place, name, category, area, day, zone, start, end, stay, admission, free, priority,
                place.getLat(), place.getLng(), description);
    }

    private EventOccurrence event(Place place, String name, PlaceCategory category, Area area,
                                  LocalDate day, ZoneId zone, String start, String end, int stay,
                                  String admission, boolean free, int priority,
                                  double lat, double lng, String description) {
        LocalDateTime starts = LocalDateTime.of(day, LocalTime.parse(start));
        LocalDateTime ends = LocalDateTime.of(day, LocalTime.parse(end));
        return new EventOccurrence(
                place, name, category, area, lat, lng,
                starts.atZone(zone).toInstant(),
                ends.atZone(zone).toInstant(),
                stay, new BigDecimal(admission), free, description, priority);
    }
}
