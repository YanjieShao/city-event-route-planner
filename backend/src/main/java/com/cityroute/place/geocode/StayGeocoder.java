package com.cityroute.place.geocode;

import com.cityroute.place.domain.City;

import java.util.List;

public interface StayGeocoder {

    List<StayHit> search(City city, String query);
}
