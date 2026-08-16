package com.cityroute.search;

import com.cityroute.common.config.RouteProperties;
import com.cityroute.place.domain.Area;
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

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class CatalogSearchService {

    private final PlaceRepository places;
    private final EventOccurrenceRepository events;
    private final RouteProperties properties;

    public CatalogSearchService(PlaceRepository places,
                                EventOccurrenceRepository events,
                                RouteProperties properties) {
        this.places = places;
        this.events = events;
        this.properties = properties;
    }

    @Transactional(readOnly = true)
    public Page<CatalogItem> search(String q,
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
        for (EventOccurrence event : events.findAllWithPlace()) {
            items.add(fromEvent(event));
        }
        String needle = q == null || q.isBlank() ? null : q.toLowerCase(Locale.ROOT).trim();
        ZoneId zone = ZoneId.of(properties.timezone());
        List<CatalogItem> filtered = items.stream()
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
        return search(null, null, null, null, null, "name", Pageable.unpaged()).getContent();
    }

    private static boolean openOnDate(CatalogItem item, LocalDate openOn, ZoneId zone) {
        if ("EVENT".equals(item.kind())) {
            return item.startsAt() != null && LocalDate.ofInstant(item.startsAt(), zone).equals(openOn);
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
                place.catalogId(), "PLACE", place.getName(), place.getCategory(), place.getArea(),
                place.getLat(), place.getLng(), place.getDescription(), place.isFree(),
                place.getAdmissionEur(), place.getStayMinutes(), place.getPriority(),
                place.locationKey(), hours, null, null);
    }

    static CatalogItem fromEvent(EventOccurrence event) {
        return new CatalogItem(
                event.catalogId(), "EVENT", event.getName(), event.getCategory(), event.getArea(),
                event.getLat(), event.getLng(), event.getDescription(), event.isFree(),
                event.getAdmissionEur(), event.getStayMinutes(), event.getPriority(),
                event.locationKey(), List.of(), event.getStartsAt(), event.getEndsAt());
    }
}
