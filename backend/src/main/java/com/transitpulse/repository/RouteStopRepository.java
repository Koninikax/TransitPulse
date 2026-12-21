package com.transitpulse.repository;

import com.transitpulse.domain.RouteStop;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RouteStopRepository extends JpaRepository<RouteStop, UUID> {
    List<RouteStop> findByRouteIdOrderBySequence(UUID routeId);
    List<RouteStop> findByStopIdOrderBySequence(UUID stopId);
}
