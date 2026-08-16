package com.cityroute.place.repository;

import com.cityroute.place.domain.Place;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PlaceRepository extends JpaRepository<Place, Long> {

    @Query("SELECT DISTINCT p FROM Place p LEFT JOIN FETCH p.openingHours")
    List<Place> findAllWithHours();

    Optional<Place> findByName(String name);

    Optional<Place> findByOsmId(String osmId);

    boolean existsByOsmId(String osmId);
}
