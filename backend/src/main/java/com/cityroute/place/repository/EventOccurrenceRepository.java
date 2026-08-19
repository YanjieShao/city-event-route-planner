package com.cityroute.place.repository;

import com.cityroute.place.domain.City;
import com.cityroute.place.domain.EventOccurrence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;

public interface EventOccurrenceRepository extends JpaRepository<EventOccurrence, Long> {

    List<EventOccurrence> findByCity(City city);

    long countByCity(City city);

    @Query("SELECT e FROM EventOccurrence e LEFT JOIN FETCH e.place")
    List<EventOccurrence> findAllWithPlace();

    List<EventOccurrence> findByStartsAtBetween(Instant start, Instant end);
}
