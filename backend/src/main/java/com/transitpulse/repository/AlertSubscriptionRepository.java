package com.transitpulse.repository;

import com.transitpulse.domain.AlertSubscription;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertSubscriptionRepository extends JpaRepository<AlertSubscription, UUID> {
    List<AlertSubscription> findByRouteIdAndActiveTrue(UUID routeId);
    List<AlertSubscription> findByStopIdAndActiveTrue(UUID stopId);
    List<AlertSubscription> findBySubscriberId(UUID subscriberId);
}
