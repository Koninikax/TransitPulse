package com.transitpulse.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "route_stops", uniqueConstraints = @UniqueConstraint(columnNames = {"route_id", "stop_id", "sequence"}))
public class RouteStop {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "route_id") private Route route;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "stop_id") private Stop stop;
    @Column(nullable = false) private int sequence;
    @Column(name = "distance_meters") private Integer distanceMeters;
    public UUID getId() { return id; }
    public Route getRoute() { return route; }
    public Stop getStop() { return stop; }
    public int getSequence() { return sequence; }
    public Integer getDistanceMeters() { return distanceMeters; }
    public void setRoute(Route value) { route = value; }
    public void setStop(Stop value) { stop = value; }
    public void setSequence(int value) { sequence = value; }
    public void setDistanceMeters(Integer value) { distanceMeters = value; }
}
