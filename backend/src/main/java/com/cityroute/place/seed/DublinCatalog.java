package com.cityroute.place.seed;

import com.cityroute.place.domain.Area;
import com.cityroute.place.domain.Place;
import com.cityroute.place.domain.PlaceCategory;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Hand-picked Dublin stops, not a random POI dump. Distances, closed Mondays
 * and far-out Howth exist so the solver has real skip reasons to explain.
 */
public final class DublinCatalog {

    private DublinCatalog() {
    }

    public static List<Place> places() {
        List<Place> places = new ArrayList<>();
        places.add(place("Trinity College", PlaceCategory.MUSEUM, Area.GRAFTON,
                53.3438, -6.2546, "Book of Kells, the Campanile, and the Long Room.",
                "18.00", false, 90, 5, everyday("09:30", "17:00")));
        places.add(place("National Gallery of Ireland", PlaceCategory.GALLERY, Area.GEORGIAN,
                53.3410, -6.2525, "Irish and European painting; free general admission.",
                "0", true, 90, 5, thuLate("09:15", "17:30", "20:30")));
        places.add(place("National Museum of Ireland — Archaeology", PlaceCategory.MUSEUM, Area.GEORGIAN,
                53.3403, -6.2549, "Bog bodies, Viking Dublin, and prehistoric gold. Closed Monday.",
                "0", true, 90, 4, closedDays(EnumSet.of(DayOfWeek.MONDAY), "10:00", "17:00")));
        places.add(place("Dublin Castle", PlaceCategory.LANDMARK, Area.GRAFTON,
                53.3429, -6.2674, "State apartments and the medieval Record Tower.",
                "8.00", false, 45, 4, everyday("09:45", "17:15")));
        places.add(place("Chester Beatty", PlaceCategory.GALLERY, Area.GRAFTON,
                53.3425, -6.2672, "Manuscripts and East Asian art beside Dublin Castle. Closed Monday.",
                "0", true, 60, 4, closedDays(EnumSet.of(DayOfWeek.MONDAY), "09:45", "17:30")));
        places.add(place("Christ Church Cathedral", PlaceCategory.LANDMARK, Area.TEMPLE_BAR,
                53.3435, -6.2711, "Crypt, mummified cat and rat, and city views from the belfry.",
                "9.00", false, 45, 3, everyday("09:00", "17:00")));
        places.add(place("Dublinia", PlaceCategory.MUSEUM, Area.TEMPLE_BAR,
                53.3434, -6.2718, "Viking and medieval Dublin next to Christ Church.",
                "15.00", false, 90, 3, everyday("10:00", "17:30")));
        places.add(place("St Patrick's Cathedral", PlaceCategory.LANDMARK, Area.TEMPLE_BAR,
                53.3395, -6.2714, "Jonathan Swift's cathedral, a short walk from the Liberties.",
                "9.00", false, 45, 3, everyday("09:30", "17:00")));
        places.add(place("Marsh's Library", PlaceCategory.LANDMARK, Area.TEMPLE_BAR,
                53.3390, -6.2706, "Ireland's oldest public library. Closed Sunday and Monday.",
                "7.00", false, 45, 2, closedDays(EnumSet.of(DayOfWeek.SUNDAY, DayOfWeek.MONDAY), "09:30", "17:00")));
        places.add(place("Guinness Storehouse", PlaceCategory.MUSEUM, Area.SMITHFIELD,
                53.3419, -6.2867, "Gravity Bar pint and the storehouse tour.",
                "30.00", false, 90, 5, everyday("10:00", "19:00")));
        places.add(place("Jameson Distillery Bow St", PlaceCategory.MUSEUM, Area.SMITHFIELD,
                53.3483, -6.2772, "Whiskey tasting in the old Bow Street distillery.",
                "25.00", false, 90, 3, everyday("10:00", "18:00")));
        places.add(place("Teeling Distillery", PlaceCategory.MUSEUM, Area.SMITHFIELD,
                53.3365, -6.2768, "The Liberties' working distillery.",
                "20.00", false, 90, 2, everyday("10:00", "18:00")));
        places.add(place("St Stephen's Green", PlaceCategory.PARK, Area.ST_STEPHENS_GREEN,
                53.3382, -6.2591, "The Victorian square at the top of Grafton Street.",
                "0", true, 45, 3, everyday("07:00", "22:00")));
        places.add(place("Iveagh Gardens", PlaceCategory.PARK, Area.ST_STEPHENS_GREEN,
                53.3348, -6.2612, "A quieter park with a waterfall and maze.",
                "0", true, 45, 2, everyday("08:00", "18:00")));
        places.add(place("Merrion Square Park", PlaceCategory.PARK, Area.GEORGIAN,
                53.3396, -6.2492, "Oscar Wilde statue and Georgian doorways.",
                "0", true, 45, 2, everyday("07:00", "22:00")));
        places.add(place("Grafton Street", PlaceCategory.LANDMARK, Area.GRAFTON,
                53.3417, -6.2603, "Buskers, shops, and the default meeting point.",
                "0", true, 30, 2, everyday("08:00", "22:00")));
        places.add(place("Ha'penny Bridge", PlaceCategory.LANDMARK, Area.TEMPLE_BAR,
                53.3463, -6.2631, "The Liffey footbridge everyone photographs.",
                "0", true, 20, 2, everyday("00:00", "23:59")));
        places.add(place("Temple Bar Square", PlaceCategory.LANDMARK, Area.TEMPLE_BAR,
                53.3454, -6.2628, "The tourist core; useful as a lunch pivot, noisy at night.",
                "0", true, 30, 2, everyday("08:00", "23:00")));
        places.add(place("EPIC The Irish Emigration Museum", PlaceCategory.MUSEUM, Area.DOCKLANDS,
                53.3483, -6.2478, "Interactive galleries in the CHQ vaults.",
                "19.00", false, 90, 4, everyday("10:00", "17:00")));
        places.add(place("Jeanie Johnston Tall Ship", PlaceCategory.LANDMARK, Area.DOCKLANDS,
                53.3480, -6.2435, "Famine-era replica on Custom House Quay.",
                "16.00", false, 45, 2, everyday("10:00", "16:00")));
        places.add(place("Custom House", PlaceCategory.LANDMARK, Area.DOCKLANDS,
                53.3484, -6.2531, "Gandon's riverside landmark; exterior wander.",
                "0", true, 30, 2, everyday("08:00", "20:00")));
        places.add(place("Grand Canal Dock", PlaceCategory.LANDMARK, Area.DOCKLANDS,
                53.3445, -6.2377, "Tech-quarter basin and evening walks.",
                "0", true, 30, 2, everyday("07:00", "22:00")));
        places.add(place("Samuel Beckett Bridge", PlaceCategory.LANDMARK, Area.DOCKLANDS,
                53.3472, -6.2414, "Calatrava's harp over the Liffey.",
                "0", true, 20, 2, everyday("00:00", "23:59")));
        places.add(place("GPO Witness History", PlaceCategory.MUSEUM, Area.GRAFTON,
                53.3494, -6.2606, "1916 Rising exhibition in the General Post Office.",
                "15.00", false, 60, 3, everyday("10:00", "17:00")));
        places.add(place("The Spire", PlaceCategory.LANDMARK, Area.GRAFTON,
                53.3498, -6.2603, "The Monument of Light on O'Connell Street.",
                "0", true, 15, 1, everyday("00:00", "23:59")));
        places.add(place("Hugh Lane Gallery", PlaceCategory.GALLERY, Area.GRAFTON,
                53.3542, -6.2647, "Modern art and Bacon's studio. Closed Monday.",
                "0", true, 90, 3, closedDays(EnumSet.of(DayOfWeek.MONDAY), "10:00", "18:00")));
        places.add(place("Phoenix Park Visitor Centre", PlaceCategory.PARK, Area.PHOENIX_PARK,
                53.3559, -6.3298, "Europe's largest enclosed city park. A long walk from Grafton.",
                "0", true, 45, 3, everyday("09:30", "18:00")));
        places.add(place("Dublin Zoo", PlaceCategory.PARK, Area.PHOENIX_PARK,
                53.3561, -6.3053, "A half-day on its own; too far for a packed Grafton loop.",
                "22.00", false, 120, 3, everyday("09:30", "18:00")));
        places.add(place("Kilmainham Gaol", PlaceCategory.MUSEUM, Area.KILMAINHAM,
                53.3419, -6.3098, "Guided tour of the 1916 prison. Timed entry.",
                "8.00", false, 90, 5, everyday("09:30", "18:00")));
        places.add(place("IMMA", PlaceCategory.GALLERY, Area.KILMAINHAM,
                53.3433, -6.3000, "Irish Museum of Modern Art at the Royal Hospital. Closed Monday.",
                "0", true, 90, 3, closedDays(EnumSet.of(DayOfWeek.MONDAY), "10:00", "17:00")));
        places.add(place("Irish National War Memorial Gardens", PlaceCategory.PARK, Area.KILMAINHAM,
                53.3436, -6.3170, "Lutyens gardens on the Liffey at Islandbridge.",
                "0", true, 45, 2, everyday("08:00", "18:00")));
        places.add(place("Bewley's Grafton Street", PlaceCategory.CAFE, Area.GRAFTON,
                53.3415, -6.2606, "Stained glass, sticky buns, and a sit-down on Grafton Street.",
                "8.00", false, 30, 2, everyday("08:00", "19:00")));
        places.add(place("Avoca Cafe Suffolk Street", PlaceCategory.CAFE, Area.GRAFTON,
                53.3428, -6.2615, "Irish design shop with a reliable cafe upstairs.",
                "12.00", false, 30, 2, everyday("09:00", "18:00")));
        places.add(place("The Brazen Head", PlaceCategory.PUB, Area.TEMPLE_BAR,
                53.3450, -6.2765, "Claims to be Dublin's oldest pub.",
                "15.00", false, 45, 2, everyday("10:30", "23:30")));
        places.add(place("The Palace Bar", PlaceCategory.PUB, Area.TEMPLE_BAR,
                53.3456, -6.2598, "Victorian snug on Fleet Street; trad sessions some evenings.",
                "12.00", false, 45, 3, everyday("12:00", "23:30")));
        places.add(place("The Winding Stair", PlaceCategory.FOOD, Area.TEMPLE_BAR,
                53.3464, -6.2635, "Bookshop downstairs, Irish room upstairs over the Liffey.",
                "18.00", false, 30, 3, everyday("12:00", "22:00")));
        places.add(place("Little Museum of Dublin", PlaceCategory.MUSEUM, Area.ST_STEPHENS_GREEN,
                53.3389, -6.2585, "Twentieth-century Dublin in a Georgian house.",
                "10.00", false, 60, 3, everyday("10:00", "17:00")));
        places.add(place("Natural History Museum", PlaceCategory.MUSEUM, Area.GEORGIAN,
                53.3394, -6.2533, "The Dead Zoo. Closed Sunday and Monday.",
                "0", true, 60, 2, closedDays(EnumSet.of(DayOfWeek.SUNDAY, DayOfWeek.MONDAY), "10:00", "17:00")));
        places.add(place("National Library of Ireland", PlaceCategory.LANDMARK, Area.GEORGIAN,
                53.3411, -6.2544, "Yeats exhibition and the reading room. Closed Sunday.",
                "0", true, 45, 2, closedDays(EnumSet.of(DayOfWeek.SUNDAY), "09:30", "17:00")));
        places.add(place("Irish Whiskey Museum", PlaceCategory.MUSEUM, Area.GRAFTON,
                53.3444, -6.2605, "Tasting rooms a minute off Grafton Street.",
                "22.00", false, 60, 2, everyday("10:00", "18:00")));
        places.add(place("St Ann's Church", PlaceCategory.LANDMARK, Area.GRAFTON,
                53.3412, -6.2587, "Dawson Street church; lunchtime recitals some weekdays.",
                "0", true, 30, 1, everyday("10:00", "16:00")));
        places.add(place("Powerscourt Townhouse", PlaceCategory.LANDMARK, Area.GRAFTON,
                53.3424, -6.2610, "Covered market and Georgian staircase off South William Street.",
                "0", true, 30, 2, everyday("10:00", "18:00")));
        places.add(place("Howth Harbour", PlaceCategory.LANDMARK, Area.DOCKLANDS,
                53.3890, -6.0636, "Cliff walks and fish-and-chips. Not a walking leg from Grafton.",
                "0", true, 45, 2, everyday("08:00", "20:00")));
        places.add(place("Poolbeg Lighthouse", PlaceCategory.LANDMARK, Area.DOCKLANDS,
                53.3422, -6.2014, "The red lighthouse at the end of the Great South Wall.",
                "0", true, 45, 2, everyday("07:00", "21:00")));
        places.add(place("Meeting House Square", PlaceCategory.LANDMARK, Area.TEMPLE_BAR,
                53.3450, -6.2650, "Saturday food market and outdoor screenings.",
                "0", true, 30, 2, everyday("08:00", "22:00")));
        return places;
    }

    private static Place place(String name, PlaceCategory category, Area area,
                               double lat, double lng, String description,
                               String admission, boolean free, int stay, int priority,
                               Consumer<Place> hours) {
        BigDecimal eur = new BigDecimal(admission);
        Place place = new Place(name, category, area, lat, lng, description, eur, free, stay, priority);
        place.setCity(com.cityroute.place.domain.City.DUBLIN);
        hours.accept(place);
        return place;
    }

    private static Consumer<Place> everyday(String open, String close) {
        return place -> place.everyday(LocalTime.parse(open), LocalTime.parse(close));
    }

    private static Consumer<Place> closedDays(Set<DayOfWeek> closed, String open, String close) {
        return place -> place.weekdaysExcept(closed, LocalTime.parse(open), LocalTime.parse(close));
    }

    private static Consumer<Place> thuLate(String open, String close, String thursdayClose) {
        return place -> {
            place.everyday(LocalTime.parse(open), LocalTime.parse(close));
            place.putHours(DayOfWeek.THURSDAY, LocalTime.parse(open), LocalTime.parse(thursdayClose));
        };
    }
}
