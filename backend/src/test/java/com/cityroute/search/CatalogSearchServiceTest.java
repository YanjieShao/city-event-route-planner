package com.cityroute.search;

import com.cityroute.common.config.RouteProperties;
import com.cityroute.place.domain.Area;
import com.cityroute.place.domain.Place;
import com.cityroute.place.domain.PlaceCategory;
import com.cityroute.place.repository.EventOccurrenceRepository;
import com.cityroute.place.repository.PlaceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CatalogSearchServiceTest {

    @Mock
    private PlaceRepository places;
    @Mock
    private EventOccurrenceRepository events;

    private CatalogSearchService search;

    @BeforeEach
    void setUp() {
        RouteProperties properties = new RouteProperties(
                "Europe/Dublin",
                new RouteProperties.Security("secret-secret-secret-secret-secret", Duration.ofHours(2)),
                new RouteProperties.Cors(List.of("http://localhost:5173")),
                new RouteProperties.Seed(false),
                new RouteProperties.Osm(false, "http://localhost", Duration.ofSeconds(5)),
                new RouteProperties.Llm("", "http://localhost", "gpt", Duration.ofSeconds(5)),
                new RouteProperties.Walking(4.5, 45));
        search = new CatalogSearchService(places, events, properties);
    }

    @Test
    void filtersByKeywordCategoryAreaAndMondayOpening() {
        Place trinity = place("Trinity College", PlaceCategory.MUSEUM, Area.GRAFTON, false);
        trinity.everyday(LocalTime.of(9, 30), LocalTime.of(17, 0));
        Place gallery = place("Hugh Lane Gallery", PlaceCategory.GALLERY, Area.GRAFTON, true);
        gallery.weekdaysExcept(java.util.EnumSet.of(DayOfWeek.MONDAY), LocalTime.of(10, 0), LocalTime.of(18, 0));
        when(places.findAllWithHours()).thenReturn(List.of(trinity, gallery));
        when(events.findAllWithPlace()).thenReturn(List.of());

        Page<CatalogItem> mondayMuseums = search.search("trinity", PlaceCategory.MUSEUM, Area.GRAFTON,
                false, LocalDate.of(2026, 8, 17), "name", PageRequest.of(0, 10));
        assertThat(mondayMuseums.getContent()).extracting(CatalogItem::name).containsExactly("Trinity College");

        Page<CatalogItem> mondayGalleries = search.search(null, PlaceCategory.GALLERY, null,
                true, LocalDate.of(2026, 8, 17), "name", PageRequest.of(0, 10));
        assertThat(mondayGalleries.getContent()).isEmpty();
    }

    private static Place place(String name, PlaceCategory category, Area area, boolean free) {
        Place place = new Place(name, category, area, 53.34, -6.26, name + " description",
                free ? BigDecimal.ZERO : new BigDecimal("10.00"), free, 90, 4);
        place.setId((long) (name.hashCode() & 0xffff));
        return place;
    }
}
