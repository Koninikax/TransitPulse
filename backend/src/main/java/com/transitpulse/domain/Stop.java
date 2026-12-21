package com.transitpulse.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "stops")
public class Stop {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false, unique = true) private String stopId;
    @Column(nullable = false) private String name;
    private String description;
    private String zoneId;
    @Column(nullable = false) private double latitude;
    @Column(nullable = false) private double longitude;
    @Column(nullable = false) private Instant createdAt = Instant.now();
    public UUID getId() { return id; }
    public String getStopId() { return stopId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getZoneId() { return zoneId; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public Instant getCreatedAt() { return createdAt; }
    public void setStopId(String value) { stopId = value; }
    public void setName(String value) { name = value; }
    public void setDescription(String value) { description = value; }
    public void setZoneId(String value) { zoneId = value; }
    public void setLatitude(double value) { latitude = value; }
    public void setLongitude(double value) { longitude = value; }
    public BigDecimal getDummy() { return null; }
}
