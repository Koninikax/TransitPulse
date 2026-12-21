package com.transitpulse.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "report_verifications", uniqueConstraints = @UniqueConstraint(columnNames = {"incident_id", "reporter_id"}))
public class ReportVerification {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name = "incident_id", nullable = false) private UUID incidentId;
    @Column(name = "reporter_id", nullable = false) private UUID reporterId;
    @Column(nullable = false) private boolean accurate;
    @Column(nullable = false) private Instant createdAt = Instant.now();
    public UUID getId() { return id; }
    public UUID getIncidentId() { return incidentId; }
    public UUID getReporterId() { return reporterId; }
    public boolean isAccurate() { return accurate; }
    public Instant getCreatedAt() { return createdAt; }
    public void setIncidentId(UUID value) { incidentId = value; }
    public void setReporterId(UUID value) { reporterId = value; }
    public void setAccurate(boolean value) { accurate = value; }
}
