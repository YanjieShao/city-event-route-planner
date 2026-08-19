package com.cityroute.place.repository;

import com.cityroute.place.domain.City;
import com.cityroute.place.domain.Place;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PlaceRepository extends JpaRepository<Place, Long> {

    @Query("SELECT DISTINCT p FROM Place p LEFT JOIN FETCH p.openingHours WHERE p.city = :city")
    List<Place> findWithHoursByCity(City city);

    @Query("SELECT DISTINCT p FROM Place p LEFT JOIN FETCH p.openingHours")
    List<Place> findAllWithHours();

    long countByCity(City city);

    List<Place> findByCity(City city);

    Optional<Place> findByCityAndName(City city, String name);

    Optional<Place> findByName(String name);

    Optional<Place> findByOsmId(String osmId);

    boolean existsByOsmId(String osmId);
}
