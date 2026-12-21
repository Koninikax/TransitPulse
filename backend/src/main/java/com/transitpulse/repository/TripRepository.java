package com.transitpulse.repository;

import com.transitpulse.domain.Trip;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TripRepository extends JpaRepository<Trip, UUID> {
    List<Trip> findByRouteId(UUID routeId);
    List<Trip> findByRouteId(UUID routeId, Pageable pageable);
    java.util.Optional<Trip> findByTripId(String tripId);
    List<Trip> findByTripIdStartingWith(String prefix);
}
