package com.cityroute.place.seed;

import com.cityroute.common.config.RouteProperties;
import com.cityroute.place.domain.Area;
import com.cityroute.place.domain.City;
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
import java.util.Set;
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
        seedCity(City.DUBLIN, DublinCatalog.places());
        seedCity(City.AMSTERDAM, AmsterdamCatalog.places());
        seedCity(City.PRAGUE, PragueCatalog.places());
        seedCity(City.KYOTO, KyotoCatalog.places());
        if (events.countByCity(City.DUBLIN) == 0) {
            events.saveAll(todaysEvents());
            log.info("Seeded Dublin events");
        }
        seedSimpleEvents(City.AMSTERDAM, "Rijksmuseum", PlaceCategory.EXHIBITION, Area.MUSEUMPLEIN,
                "14:00", "15:00", "Gallery talk at the Rijksmuseum",
                "A 60-minute talk in the Night Watch gallery. Same slot each day in this date range.");
        seedSimpleEvents(City.PRAGUE, "Old Town Square", PlaceCategory.EVENT, Area.OLD_TOWN,
                "12:00", "12:20", "Astronomical Clock chime tour",
                "A 20-minute slot under the Orloj. Same noon tour each day in this date range.");
        seedSimpleEvents(City.KYOTO, "Gion Shirakawa", PlaceCategory.EVENT, Area.GION,
                "17:30", "18:15", "Gion lantern walk",
                "A dusk walk along Shirakawa. Same evening slot each day in this date range.");
        collapseDuplicateEvents();
        markDailyFoodMarkets();
    }

    private void seedCity(City city, List<Place> catalog) {
        Set<String> existing = places.findByCity(city).stream().map(Place::getName).collect(Collectors.toSet());
        List<Place> missing = catalog.stream().filter(place -> !existing.contains(place.getName())).toList();
        if (missing.isEmpty()) {
            return;
        }
        places.saveAll(missing);
        log.info("Seeded {} {} places", missing.size(), city.displayName());
    }

    private void seedSimpleEvents(City city, String placeName, PlaceCategory category, Area area,
                                  String start, String end, String title, String description) {
        if (events.countByCity(city) > 0) {
            return;
        }
        Place host = places.findByCityAndName(city, placeName).orElse(null);
        if (host == null) {
            return;
        }
        ZoneId zone = city.zone();
        LocalDate startDay = LocalDate.ofInstant(clock.instant(), zone);
        EventOccurrence row = event(host, title, category, area, startDay, zone, start, end, 45,
                "0", true, 3, description);
        row.setRepeatsDaily(true);
        row.setSeriesEndsAt(LocalDateTime.of(startDay.plusDays(9), LocalTime.parse(end)).atZone(zone).toInstant());
        events.save(row);
        log.info("Seeded repeating {} event {}", city.displayName(), title);
    }

    private List<EventOccurrence> todaysEvents() {
        ZoneId zone = ZoneId.of(properties.timezone());
        LocalDate day = LocalDate.ofInstant(clock.instant(), zone);
        Map<String, Place> byName = places.findByCity(City.DUBLIN).stream()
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
        EventOccurrence row = new EventOccurrence(
                place, name, category, area, lat, lng,
                starts.atZone(zone).toInstant(),
                ends.atZone(zone).toInstant(),
                stay, new BigDecimal(admission), free, description, priority);
        if (category == PlaceCategory.FOOD) {
            row.setRepeatsDaily(true);
            row.setSeriesEndsAt(ends.atZone(zone).plusDays(9).toInstant());
        }
        return row;
    }

    private void collapseDuplicateEvents() {
        Map<String, List<EventOccurrence>> groups = events.findAll().stream()
                .collect(Collectors.groupingBy(event -> event.getCity() + "|" + event.getName() + "|"
                        + Math.round(event.getLat() * 10_000) + "|" + Math.round(event.getLng() * 10_000)));
        for (List<EventOccurrence> group : groups.values()) {
            if (group.size() < 2) {
                continue;
            }
            group.sort(java.util.Comparator.comparing(EventOccurrence::getId));
            EventOccurrence keep = group.getFirst();
            java.time.Instant last = keep.getEndsAt();
            for (EventOccurrence row : group) {
                if (row.getEndsAt().isAfter(last)) {
                    last = row.getEndsAt();
                }
            }
            keep.setRepeatsDaily(true);
            keep.setSeriesEndsAt(last);
            events.save(keep);
            events.deleteAll(group.subList(1, group.size()));
        }
    }

    private void markDailyFoodMarkets() {
        for (EventOccurrence event : events.findAll()) {
            if (event.getCategory() != PlaceCategory.FOOD) {
                continue;
            }
            boolean dirty = false;
            if (!event.isRepeatsDaily()) {
                event.setRepeatsDaily(true);
                dirty = true;
            }
            if (event.getSeriesEndsAt() == null) {
                event.setSeriesEndsAt(event.getEndsAt().plus(java.time.Duration.ofDays(9)));
                dirty = true;
            }
            if (dirty) {
                events.save(event);
            }
        }
    }
}
