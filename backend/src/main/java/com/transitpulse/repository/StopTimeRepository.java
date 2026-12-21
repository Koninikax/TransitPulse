package com.transitpulse.repository;

import com.transitpulse.domain.StopTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StopTimeRepository extends JpaRepository<StopTime, UUID> {
    List<StopTime> findByTripIdAndStopIdOrderBySequence(UUID tripId, UUID stopId);
    List<StopTime> findByTripIdOrderBySequence(UUID tripId);
    List<StopTime> findByStopIdOrderByArrivalTime(UUID stopId);
}
