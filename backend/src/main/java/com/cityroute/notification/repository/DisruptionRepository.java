package com.cityroute.notification.repository;

import com.cityroute.notification.domain.Disruption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface DisruptionRepository extends JpaRepository<Disruption, Long> {

    List<Disruption> findByStartsAtLessThanAndEndsAtGreaterThan(Instant dayEnd, Instant dayStart);

    boolean existsByPublicKey(String publicKey);
}
