package com.cityroute.place.seed;

import com.cityroute.place.domain.Area;
import com.cityroute.place.domain.City;
import com.cityroute.place.domain.Place;
import com.cityroute.place.domain.PlaceCategory;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;
import java.util.function.Consumer;

final class SeedPlaces {

    private SeedPlaces() {
    }

    static Place place(City city,
                       String name,
                       PlaceCategory category,
                       Area area,
                       double lat,
                       double lng,
                       String description,
                       String admission,
                       boolean free,
                       int stay,
                       int priority,
                       Consumer<Place> hours) {
        Place place = new Place(name, category, area, lat, lng, description,
                new BigDecimal(admission), free, stay, priority);
        place.setCity(city);
        hours.accept(place);
        return place;
    }

    static Consumer<Place> everyday(String open, String close) {
        return place -> place.everyday(LocalTime.parse(open), LocalTime.parse(close));
    }

    static Consumer<Place> closedDays(Set<DayOfWeek> closed, String open, String close) {
        return place -> place.weekdaysExcept(closed, LocalTime.parse(open), LocalTime.parse(close));
    }
}
