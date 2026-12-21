package com.transitpulse.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "incidents")
public class Incident {
    public enum Type { DELAY, DIVERSION, STOP_CLOSED, OVERCROWDING, OTHER }
    public enum Status { REPORTED, CONFIRMED, RESOLVED, EXPIRED }
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(nullable = false) private String title;
    @Column(nullable = false, length = 2000) private String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Type type;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status = Status.REPORTED;
    private UUID routeId;
    private UUID stopId;
    @Column(nullable = false) private Instant reportedAt = Instant.now();
    private Instant expiresAt;
    private Instant resolvedAt;
    private UUID reporterId;
    private Integer reporterTrustScore = 0;
    @Column(precision = 10, scale = 7) private BigDecimal latitude;
    @Column(precision = 10, scale = 7) private BigDecimal longitude;
    public UUID getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Type getType() { return type; }
    public Status getStatus() { return status; }
    public UUID getRouteId() { return routeId; }
    public UUID getStopId() { return stopId; }
    public Instant getReportedAt() { return reportedAt; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getResolvedAt() { return resolvedAt; }
    public UUID getReporterId() { return reporterId; }
    public Integer getReporterTrustScore() { return reporterTrustScore; }
    public BigDecimal getLatitude() { return latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public void setTitle(String value) { title = value; }
    public void setDescription(String value) { description = value; }
    public void setType(Type value) { type = value; }
    public void setStatus(Status value) { status = value; }
    public void setRouteId(UUID value) { routeId = value; }
    public void setStopId(UUID value) { stopId = value; }
    public void setReportedAt(Instant value) { reportedAt = value; }
    public void setExpiresAt(Instant value) { expiresAt = value; }
    public void setResolvedAt(Instant value) { resolvedAt = value; }
    public void setReporterId(UUID value) { reporterId = value; }
    public void setReporterTrustScore(Integer value) { reporterTrustScore = value; }
    public void setLatitude(BigDecimal value) { latitude = value; }
    public void setLongitude(BigDecimal value) { longitude = value; }
}
