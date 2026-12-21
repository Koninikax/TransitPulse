package com.transitpulse.web.dto;

import com.transitpulse.domain.AlertSubscription;
import java.time.Instant;
import java.util.UUID;

public record SubscriptionResponse(UUID id, UUID routeId, UUID stopId, String routeName, String stopName,
    boolean active, Instant createdAt) {
    public static SubscriptionResponse of(AlertSubscription subscription, String routeName, String stopName) {
        return new SubscriptionResponse(subscription.getId(), subscription.getRouteId(),
            subscription.getStopId(), routeName, stopName, subscription.isActive(), subscription.getCreatedAt());
    }
}
