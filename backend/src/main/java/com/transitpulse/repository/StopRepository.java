package com.transitpulse.repository;

import com.transitpulse.domain.Stop;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StopRepository extends JpaRepository<Stop, UUID> {
    Optional<Stop> findByStopId(String stopId);
    List<Stop> findByStopIdStartingWith(String prefix);
    List<Stop> findByNameContainingIgnoreCase(String name, Pageable pageable);
    @Query(value = "SELECT *, (6371000 * acos(LEAST(1.0, GREATEST(-1.0, cos(radians(:lat)) * cos(radians(latitude)) * cos(radians(longitude) - radians(:lon)) + sin(radians(:lat)) * sin(radians(latitude)))))) AS distance FROM stops ORDER BY distance", nativeQuery = true)
    List<Stop> findNearby(@Param("lat") double lat, @Param("lon") double lon, Pageable pageable);
    @Query(value = "SELECT s.*, (6371000 * acos(LEAST(1.0, GREATEST(-1.0, cos(radians(:lat)) * cos(radians(s.latitude)) * cos(radians(s.longitude) - radians(:lon)) + sin(radians(:lat)) * sin(radians(s.latitude)))))) AS dist FROM stops s WHERE (:q = '' OR s.name ILIKE '%' || :q || '%') AND s.latitude BETWEEN :minLat AND :maxLat AND s.longitude BETWEEN :minLon AND :maxLon AND (6371000 * acos(LEAST(1.0, GREATEST(-1.0, cos(radians(:lat)) * cos(radians(s.latitude)) * cos(radians(s.longitude) - radians(:lon)) + sin(radians(:lat)) * sin(radians(s.latitude)))))) <= :radiusM ORDER BY dist", nativeQuery = true)
    List<Stop> searchNear(@Param("q") String q, @Param("lat") double lat, @Param("lon") double lon,
        @Param("minLat") double minLat, @Param("maxLat") double maxLat, @Param("minLon") double minLon, @Param("maxLon") double maxLon,
        @Param("radiusM") double radiusM, Pageable pageable);
}
