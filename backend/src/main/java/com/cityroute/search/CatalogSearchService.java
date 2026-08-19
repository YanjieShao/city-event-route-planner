package com.cityroute.search;

import com.cityroute.place.domain.Area;
import com.cityroute.place.domain.City;
import com.cityroute.place.domain.EventOccurrence;
import com.cityroute.place.domain.Place;
import com.cityroute.place.domain.PlaceCategory;
import com.cityroute.place.repository.EventOccurrenceRepository;
import com.cityroute.place.repository.PlaceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class CatalogSearchService {

    private final PlaceRepository places;
    private final EventOccurrenceRepository events;

    public CatalogSearchService(PlaceRepository places, EventOccurrenceRepository events) {
        this.places = places;
        this.events = events;
    }

    @Transactional(readOnly = true)
    public Page<CatalogItem> search(String q,
                                    City city,
                                    PlaceCategory category,
                                    Area area,
                                    Boolean free,
                                    LocalDate openOn,
                                    String sort,
                                    Pageable pageable) {
        List<CatalogItem> items = new ArrayList<>();
        for (Place place : places.findAllWithHours()) {
            items.add(fromPlace(place));
        }
        items.addAll(collapseEvents(events.findAllWithPlace()));
        String needle = q == null || q.isBlank() ? null : q.toLowerCase(Locale.ROOT).trim();
        City filterCity = city == null ? City.DUBLIN : city;
        ZoneId zone = filterCity.zone();
        List<CatalogItem> filtered = items.stream()
                .filter(item -> item.city() == filterCity)
                .filter(item -> needle == null
                        || item.name().toLowerCase(Locale.ROOT).contains(needle)
                        || item.description().toLowerCase(Locale.ROOT).contains(needle))
                .filter(item -> category == null || item.category() == category)
                .filter(item -> area == null || item.area() == area)
                .filter(item -> free == null || item.free() == free)
                .filter(item -> openOn == null || openOnDate(item, openOn, zone))
                .sorted(comparator(sort))
                .toList();
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        List<CatalogItem> slice = start >= filtered.size() ? List.of() : filtered.subList(start, end);
        return new PageImpl<>(slice, pageable, filtered.size());
    }

    @Transactional(readOnly = true)
    public List<CatalogItem> all() {
        return search(null, null, null, null, null, null, "name", Pageable.unpaged()).getContent();
    }

    private static boolean openOnDate(CatalogItem item, LocalDate openOn, ZoneId zone) {
        if ("EVENT".equals(item.kind())) {
            if (item.startsAt() == null) {
                return false;
            }
            LocalDate start = LocalDate.ofInstant(item.startsAt(), zone);
            if (item.repeatsDaily()) {
                LocalDate end = item.seriesEndsAt() == null
                        ? start
                        : LocalDate.ofInstant(item.seriesEndsAt(), zone);
                return !openOn.isBefore(start) && !openOn.isAfter(end);
            }
            return start.equals(openOn);
        }
        int iso = openOn.getDayOfWeek().getValue();
        return item.hours().stream().anyMatch(hours -> hours.dayOfWeek() == iso);
    }

    private static Comparator<CatalogItem> comparator(String sort) {
        Comparator<CatalogItem> byName = Comparator.comparing(CatalogItem::name, String.CASE_INSENSITIVE_ORDER);
        if (sort == null || sort.isBlank() || "name".equalsIgnoreCase(sort)) {
            return byName;
        }
        if ("stayMinutes".equalsIgnoreCase(sort) || "stay".equalsIgnoreCase(sort)) {
            return Comparator.comparingInt(CatalogItem::stayMinutes).thenComparing(byName);
        }
        if ("admissionEur".equalsIgnoreCase(sort) || "price".equalsIgnoreCase(sort)) {
            return Comparator.comparing(item -> item.admissionEur() == null
                    ? java.math.BigDecimal.ZERO : item.admissionEur());
        }
        if ("priority".equalsIgnoreCase(sort)) {
            return Comparator.comparingInt(CatalogItem::priority).reversed().thenComparing(byName);
        }
        return byName;
    }

    static CatalogItem fromPlace(Place place) {
        List<CatalogItem.HoursJson> hours = place.getOpeningHours().stream()
                .map(CatalogItem.HoursJson::from)
                .sorted(Comparator.comparingInt(CatalogItem.HoursJson::dayOfWeek))
                .toList();
        return new CatalogItem(
                place.catalogId(), "PLACE", place.getCity() == null ? City.DUBLIN : place.getCity(), place.getName(), place.getCategory(), place.getArea(),
                place.getLat(), place.getLng(), place.getDescription(), place.isFree(),
                place.getAdmissionEur(), place.getStayMinutes(), place.getPriority(),
                place.locationKey(), hours, null, null, false, null);
    }

    static CatalogItem fromEvent(EventOccurrence event) {
        Instant seriesEnd = event.getSeriesEndsAt() == null ? event.getEndsAt() : event.getSeriesEndsAt();
        return new CatalogItem(
                event.catalogId(), "EVENT", event.getCity() == null ? City.DUBLIN : event.getCity(), event.getName(), event.getCategory(), event.getArea(),
                event.getLat(), event.getLng(), event.getDescription(), event.isFree(),
                event.getAdmissionEur(), event.getStayMinutes(), event.getPriority(),
                event.locationKey(), List.of(), event.getStartsAt(), event.getEndsAt(), event.isRepeatsDaily(),
                seriesEnd);
    }

    static List<CatalogItem> collapseEvents(List<EventOccurrence> events) {
        Map<String, List<EventOccurrence>> groups = new java.util.LinkedHashMap<>();
        for (EventOccurrence event : events) {
            String key = event.getCity() + "|" + event.getName() + "|"
                    + Math.round(event.getLat() * 10_000) + "|" + Math.round(event.getLng() * 10_000);
            groups.computeIfAbsent(key, ignored -> new ArrayList<>()).add(event);
        }
        List<CatalogItem> items = new ArrayList<>();
        for (List<EventOccurrence> group : groups.values()) {
            group.sort(Comparator.comparing(EventOccurrence::getId));
            EventOccurrence first = group.getFirst();
            Instant lastEnd = first.getEndsAt();
            for (EventOccurrence row : group) {
                Instant end = row.getSeriesEndsAt() == null ? row.getEndsAt() : row.getSeriesEndsAt();
                if (end.isAfter(lastEnd)) {
                    lastEnd = end;
                }
            }
            boolean series = group.size() > 1 || first.isRepeatsDaily();
            items.add(new CatalogItem(
                    first.catalogId(), "EVENT", first.getCity() == null ? City.DUBLIN : first.getCity(),
                    first.getName(), first.getCategory(), first.getArea(),
                    first.getLat(), first.getLng(), first.getDescription(), first.isFree(),
                    first.getAdmissionEur(), first.getStayMinutes(), first.getPriority(),
                    first.locationKey(), List.of(), first.getStartsAt(), first.getEndsAt(), series, lastEnd));
        }
        return items;
    }
}
