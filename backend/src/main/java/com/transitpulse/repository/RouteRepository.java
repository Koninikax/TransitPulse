package com.transitpulse.repository;

import com.transitpulse.domain.Route;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RouteRepository extends JpaRepository<Route, UUID> {
    Optional<Route> findByAgencyIdAndRouteId(String agencyId, String routeId);
    @Query("select distinct r.agencyId, r.agencyName from Route r order by r.agencyName")
    List<Object[]> findAgencies();
    @Query(value = "SELECT DISTINCT r.id FROM routes r JOIN route_stops rs ON rs.route_id = r.id JOIN stops s ON s.id = rs.stop_id WHERE s.latitude BETWEEN :minLat AND :maxLat AND s.longitude BETWEEN :minLon AND :maxLon AND (6371000 * acos(LEAST(1.0, GREATEST(-1.0, cos(radians(:lat)) * cos(radians(s.latitude)) * cos(radians(s.longitude) - radians(:lon)) + sin(radians(:lat)) * sin(radians(s.latitude)))))) <= :radiusM", nativeQuery = true)
    List<UUID> findIdsNear(@Param("lat") double lat, @Param("lon") double lon,
        @Param("minLat") double minLat, @Param("maxLat") double maxLat, @Param("minLon") double minLon, @Param("maxLon") double maxLon,
        @Param("radiusM") double radiusM);
    @Query(value = "SELECT DISTINCT r.agency_id, r.agency_name FROM routes r JOIN route_stops rs ON rs.route_id = r.id JOIN stops s ON s.id = rs.stop_id WHERE s.latitude BETWEEN :minLat AND :maxLat AND s.longitude BETWEEN :minLon AND :maxLon AND (6371000 * acos(LEAST(1.0, GREATEST(-1.0, cos(radians(:lat)) * cos(radians(s.latitude)) * cos(radians(s.longitude) - radians(:lon)) + sin(radians(:lat)) * sin(radians(s.latitude)))))) <= :radiusM ORDER BY r.agency_name", nativeQuery = true)
    List<Object[]> findAgenciesNear(@Param("lat") double lat, @Param("lon") double lon,
        @Param("minLat") double minLat, @Param("maxLat") double maxLat, @Param("minLon") double minLon, @Param("maxLon") double maxLon,
        @Param("radiusM") double radiusM);
}
