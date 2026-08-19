package com.cityroute.place.seed;

import com.cityroute.place.domain.Area;
import com.cityroute.place.domain.City;
import com.cityroute.place.domain.Place;
import com.cityroute.place.domain.PlaceCategory;

import java.util.ArrayList;
import java.util.List;

import static com.cityroute.place.seed.SeedPlaces.everyday;
import static com.cityroute.place.seed.SeedPlaces.place;

public final class KyotoCatalog {

    private KyotoCatalog() {
    }

    public static List<Place> places() {
        City city = City.KYOTO;
        List<Place> places = new ArrayList<>();
        places.add(place(city, "Kiyomizu-dera", PlaceCategory.LANDMARK, Area.HIGASHIYAMA,
                34.9949, 135.7850, "Wooden terrace over Higashiyama.",
                "400", false, 60, 5, everyday("06:00", "18:00")));
        places.add(place(city, "Gion Shirakawa", PlaceCategory.LANDMARK, Area.GION,
                35.0037, 135.7780, "Willow canal and teahouse streets.",
                "0", true, 45, 4, everyday("08:00", "22:00")));
        places.add(place(city, "Yasaka Shrine", PlaceCategory.LANDMARK, Area.GION,
                35.0036, 135.7786, "The shrine at the end of Shijo.",
                "0", true, 30, 3, everyday("00:00", "23:59")));
        places.add(place(city, "Nishiki Market", PlaceCategory.FOOD, Area.NAKAGYO,
                35.0050, 135.7648, "Knife shops and pickled-vegetable stalls.",
                "800", false, 45, 4, everyday("10:00", "18:00")));
        places.add(place(city, "% Arabica Higashiyama", PlaceCategory.CAFE, Area.HIGASHIYAMA,
                34.9964, 135.7808, "A coffee stop on the walk down from Kiyomizu-dera.",
                "600", false, 30, 2, everyday("08:00", "18:00")));
        places.add(place(city, "Nijo Castle", PlaceCategory.LANDMARK, Area.NAKAGYO,
                35.0142, 135.7482, "Nightingale floors and the Ninomaru palace.",
                "1300", false, 90, 4, everyday("08:45", "17:00")));
        places.add(place(city, "Kyoto Imperial Palace Park", PlaceCategory.PARK, Area.NAKAGYO,
                35.0254, 135.7621, "Gravel paths around the former imperial seat.",
                "0", true, 45, 3, everyday("09:00", "17:00")));
        places.add(place(city, "Ponto-cho", PlaceCategory.FOOD, Area.NAKAGYO,
                35.0058, 135.7710, "Lantern alley between the Kamo and the shops.",
                "1500", false, 45, 3, everyday("17:00", "23:00")));
        places.add(place(city, "Gion Corner bar", PlaceCategory.PUB, Area.GION,
                35.0034, 135.7752, "A standing bar south of Shijo for a short evening stop.",
                "900", false, 45, 2, everyday("16:00", "23:00")));
        places.add(place(city, "Sanjusangendo", PlaceCategory.LANDMARK, Area.HIGASHIYAMA,
                34.9879, 135.7718, "One thousand Kannon statues in a long hall.",
                "600", false, 45, 3, everyday("08:00", "17:00")));
        places.add(place(city, "Philosopher's Path", PlaceCategory.PARK, Area.HIGASHIYAMA,
                35.0220, 135.7955, "Canal walk toward Ginkaku-ji.",
                "0", true, 45, 3, everyday("07:00", "18:00")));
        places.add(place(city, "Fushimi Inari Taisha", PlaceCategory.LANDMARK, Area.FUSHIMI,
                34.9671, 135.7727, "Orange torii mountain. A stretch from Kawaramachi on foot.",
                "0", true, 90, 5, everyday("00:00", "23:59")));
        places.add(place(city, "Kinkaku-ji", PlaceCategory.LANDMARK, Area.NAKAGYO,
                35.0394, 135.7292, "The golden pavilion in the north-west. Too far for a tight loop.",
                "500", false, 45, 5, everyday("09:00", "17:00")));
        places.add(place(city, "Arashiyama Bamboo Grove", PlaceCategory.PARK, Area.ARASHIYAMA,
                35.0094, 135.6668, "West-side bamboo. Not a walking leg from Gion.",
                "0", true, 45, 4, everyday("00:00", "23:59")));
        return places;
    }
}
