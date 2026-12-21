package com.transitpulse.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notification_outbox")
public class NotificationOutbox {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name = "incident_id", nullable = false) private UUID incidentId;
    @Column(name = "subscriber_id", nullable = false) private UUID subscriberId;
    @Column(nullable = false) private String channel;
    @Column(nullable = false) private String payload;
    @Column(nullable = false) private String status = "PENDING";
    private int attempts;
    private Instant createdAt = Instant.now();
    private Instant processedAt;
    public UUID getId() { return id; }
    public UUID getIncidentId() { return incidentId; }
    public UUID getSubscriberId() { return subscriberId; }
    public String getChannel() { return channel; }
    public String getPayload() { return payload; }
    public String getStatus() { return status; }
    public int getAttempts() { return attempts; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getProcessedAt() { return processedAt; }
    public void setIncidentId(UUID value) { incidentId = value; }
    public void setSubscriberId(UUID value) { subscriberId = value; }
    public void setChannel(String value) { channel = value; }
    public void setPayload(String value) { payload = value; }
    public void setStatus(String value) { status = value; }
    public void setAttempts(int value) { attempts = value; }
    public void setProcessedAt(Instant value) { processedAt = value; }
}
