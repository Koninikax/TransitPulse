package com.transitpulse.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "alert_subscriptions", uniqueConstraints = @UniqueConstraint(columnNames = {"subscriber_id", "route_id", "stop_id"}))
public class AlertSubscription {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name = "subscriber_id", nullable = false) private UUID subscriberId;
    @Column(name = "route_id") private UUID routeId;
    @Column(name = "stop_id") private UUID stopId;
    @Column(nullable = false) private boolean active = true;
    @Column(nullable = false) private Instant createdAt = Instant.now();
    public UUID getId() { return id; }
    public UUID getSubscriberId() { return subscriberId; }
    public UUID getRouteId() { return routeId; }
    public UUID getStopId() { return stopId; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
    public void setSubscriberId(UUID value) { subscriberId = value; }
    public void setRouteId(UUID value) { routeId = value; }
    public void setStopId(UUID value) { stopId = value; }
    public void setActive(boolean value) { active = value; }
}
