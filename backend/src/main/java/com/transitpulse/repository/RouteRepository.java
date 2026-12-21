package com.transitpulse.repository;

import com.transitpulse.domain.Route;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RouteRepository extends JpaRepository<Route, UUID> {
    Optional<Route> findByAgencyIdAndRouteId(String agencyId, String routeId);
}
