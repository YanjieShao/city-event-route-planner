package com.cityroute.place.seed;

import com.cityroute.place.domain.Area;
import com.cityroute.place.domain.City;
import com.cityroute.place.domain.Place;
import com.cityroute.place.domain.PlaceCategory;

import java.util.ArrayList;
import java.util.List;

import static com.cityroute.place.seed.SeedPlaces.everyday;
import static com.cityroute.place.seed.SeedPlaces.place;

public final class AmsterdamCatalog {

    private AmsterdamCatalog() {
    }

    public static List<Place> places() {
        City city = City.AMSTERDAM;
        List<Place> places = new ArrayList<>();
        places.add(place(city, "Rijksmuseum", PlaceCategory.MUSEUM, Area.MUSEUMPLEIN,
                52.3600, 4.8852, "Dutch Masters and the Night Watch.",
                "22.50", false, 90, 5, everyday("09:00", "17:00")));
        places.add(place(city, "Van Gogh Museum", PlaceCategory.MUSEUM, Area.MUSEUMPLEIN,
                52.3584, 4.8811, "The largest Van Gogh collection, next to the Rijksmuseum.",
                "22.00", false, 90, 5, everyday("09:00", "18:00")));
        places.add(place(city, "Stedelijk Museum", PlaceCategory.GALLERY, Area.MUSEUMPLEIN,
                52.3580, 4.8798, "Modern and contemporary art on Museumplein.",
                "20.00", false, 90, 4, everyday("10:00", "18:00")));
        places.add(place(city, "Anne Frank House", PlaceCategory.MUSEUM, Area.JORDAAN,
                52.3752, 4.8840, "The secret annex on the Prinsengracht.",
                "16.00", false, 75, 5, everyday("09:00", "22:00")));
        places.add(place(city, "Royal Palace Amsterdam", PlaceCategory.LANDMARK, Area.CENTRUM,
                52.3731, 4.8913, "The palace on Dam Square, the usual meeting point.",
                "12.50", false, 45, 4, everyday("10:00", "17:00")));
        places.add(place(city, "Begijnhof", PlaceCategory.LANDMARK, Area.CENTRUM,
                52.3694, 4.8900, "A quiet courtyard chapel a few minutes from Dam.",
                "0", true, 30, 3, everyday("09:00", "17:00")));
        places.add(place(city, "Jordaan courtyards", PlaceCategory.PARK, Area.JORDAAN,
                52.3780, 4.8835, "Hofjes and brown-café streets west of the canals.",
                "0", true, 45, 3, everyday("08:00", "22:00")));
        places.add(place(city, "Vondelpark", PlaceCategory.PARK, Area.MUSEUMPLEIN,
                52.3579, 4.8686, "The city's picnic lawn, west of Museumplein.",
                "0", true, 45, 4, everyday("00:00", "23:59")));
        places.add(place(city, "Heineken Experience", PlaceCategory.MUSEUM, Area.DE_PIJP,
                52.3578, 4.8918, "Brewery tour on the edge of De Pijp.",
                "21.00", false, 90, 3, everyday("10:30", "19:00")));
        places.add(place(city, "Albert Cuyp Market", PlaceCategory.FOOD, Area.DE_PIJP,
                52.3560, 4.8953, "Stroopwafels and herring stalls.",
                "8.00", false, 45, 3, everyday("09:00", "17:00")));
        places.add(place(city, "Canal Ring walk", PlaceCategory.LANDMARK, Area.CANAL_RING,
                52.3676, 4.8900, "Herengracht and Keizersgracht from the centre.",
                "0", true, 45, 3, everyday("08:00", "22:00")));
        places.add(place(city, "Café de Jaren", PlaceCategory.CAFE, Area.CENTRUM,
                52.3681, 4.8954, "Canal-side rooms for a sit-down between Dam and the university.",
                "8.00", false, 30, 2, everyday("09:00", "22:00")));
        places.add(place(city, "Café 't Smalle", PlaceCategory.PUB, Area.JORDAAN,
                52.3786, 4.8842, "A brown café on Egelantiersgracht.",
                "6.00", false, 45, 2, everyday("10:00", "23:00")));
        places.add(place(city, "NDSM Wharf", PlaceCategory.LANDMARK, Area.CENTRUM,
                52.4012, 4.8940, "North-shore street art. Too far to walk from Dam.",
                "0", true, 60, 2, everyday("10:00", "18:00")));
        return places;
    }
}
