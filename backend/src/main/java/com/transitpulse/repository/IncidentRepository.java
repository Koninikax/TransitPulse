package com.transitpulse.repository;

import com.transitpulse.domain.Incident;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncidentRepository extends JpaRepository<Incident, UUID> {
    List<Incident> findByRouteIdOrStopId(UUID routeId, UUID stopId, Pageable pageable);
    List<Incident> findByStatusAndExpiresAtBefore(Incident.Status status, Instant now);
    Optional<Incident> findFirstByRouteIdAndStopIdAndTypeAndStatusInOrderByReportedAtDesc(UUID routeId, UUID stopId, Incident.Type type, List<Incident.Status> statuses);
}
