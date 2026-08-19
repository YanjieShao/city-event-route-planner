package com.cityroute.notification.repository;

import com.cityroute.notification.domain.Disruption;
import com.cityroute.place.domain.City;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface DisruptionRepository extends JpaRepository<Disruption, Long> {

    List<Disruption> findByStartsAtLessThanAndEndsAtGreaterThan(Instant dayEnd, Instant dayStart);

    List<Disruption> findByCity(City city);

    Optional<Disruption> findByPublicKey(String publicKey);

    boolean existsByPublicKey(String publicKey);
}
