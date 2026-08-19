package com.cityroute.place.seed;

import com.cityroute.place.domain.Area;
import com.cityroute.place.domain.City;
import com.cityroute.place.domain.Place;
import com.cityroute.place.domain.PlaceCategory;

import java.util.ArrayList;
import java.util.List;

import static com.cityroute.place.seed.SeedPlaces.everyday;
import static com.cityroute.place.seed.SeedPlaces.place;

public final class PragueCatalog {

    private PragueCatalog() {
    }

    public static List<Place> places() {
        City city = City.PRAGUE;
        List<Place> places = new ArrayList<>();
        places.add(place(city, "Old Town Square", PlaceCategory.LANDMARK, Area.OLD_TOWN,
                50.0875, 14.4211, "Astronomical Clock and the Týn Church.",
                "0", true, 45, 5, everyday("08:00", "22:00")));
        places.add(place(city, "Charles Bridge", PlaceCategory.LANDMARK, Area.LESSER_TOWN,
                50.0865, 14.4114, "Statues over the Vltava; go early to beat the crush.",
                "0", true, 45, 5, everyday("00:00", "23:59")));
        places.add(place(city, "Prague Castle", PlaceCategory.LANDMARK, Area.CASTLE,
                50.0910, 14.4016, "St Vitus, the Golden Lane, and the castle courtyards.",
                "250", false, 90, 5, everyday("09:00", "17:00")));
        places.add(place(city, "Jewish Museum — Pinkas Synagogue", PlaceCategory.MUSEUM, Area.JOSEFOV,
                50.0900, 14.4210, "Names of Bohemian and Moravian victims on the walls.",
                "500", false, 90, 4, everyday("09:00", "18:00")));
        places.add(place(city, "Lennon Wall", PlaceCategory.LANDMARK, Area.LESSER_TOWN,
                50.0855, 14.4066, "Graffiti wall below the castle steps.",
                "0", true, 20, 3, everyday("00:00", "23:59")));
        places.add(place(city, "Kampa Museum", PlaceCategory.GALLERY, Area.LESSER_TOWN,
                50.0828, 14.4085, "Central European modern art on Kampa Island.",
                "390", false, 75, 4, everyday("10:00", "18:00")));
        places.add(place(city, "Wenceslas Square", PlaceCategory.LANDMARK, Area.OLD_TOWN,
                50.0815, 14.4254, "The boulevard from the National Museum down to New Town.",
                "0", true, 30, 3, everyday("08:00", "22:00")));
        places.add(place(city, "Café Louvre", PlaceCategory.CAFE, Area.OLD_TOWN,
                50.0819, 14.4190, "A grand café on Národní for a sit-down between stops.",
                "180", false, 30, 2, everyday("08:00", "23:00")));
        places.add(place(city, "Lokál Dlouhááá", PlaceCategory.FOOD, Area.OLD_TOWN,
                50.0908, 14.4256, "Beer-hall food a few minutes from the Square.",
                "280", false, 45, 2, everyday("11:00", "23:00")));
        places.add(place(city, "U Zlatého tygra", PlaceCategory.PUB, Area.OLD_TOWN,
                50.0856, 14.4198, "A tight taproom for a Pilsner between Old Town stops.",
                "80", false, 30, 2, everyday("15:00", "23:00")));
        places.add(place(city, "Petřín Lookout Tower", PlaceCategory.LANDMARK, Area.CASTLE,
                50.0836, 14.3953, "A mini Eiffel above the gardens.",
                "150", false, 45, 3, everyday("10:00", "22:00")));
        places.add(place(city, "Letná Park", PlaceCategory.PARK, Area.CASTLE,
                50.0955, 14.4165, "Metronome and beer garden above the river.",
                "0", true, 45, 3, everyday("07:00", "22:00")));
        places.add(place(city, "Vyšehrad", PlaceCategory.LANDMARK, Area.VINOHRADY,
                50.0645, 14.4195, "Fortress and cemetery south of the centre. A long walk.",
                "0", true, 60, 2, everyday("08:00", "18:00")));
        return places;
    }
}
