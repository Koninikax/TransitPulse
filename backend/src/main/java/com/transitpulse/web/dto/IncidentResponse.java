package com.transitpulse.web.dto;

import com.transitpulse.domain.Incident;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record IncidentResponse(UUID id, String title, String description, Incident.Type type, Incident.Status status,
    UUID routeId, UUID stopId, Instant reportedAt, Instant expiresAt, BigDecimal latitude, BigDecimal longitude,
    long confirmations, long flags) {
    public static IncidentResponse of(Incident incident, long confirmations, long flags) {
        return new IncidentResponse(incident.getId(), incident.getTitle(), incident.getDescription(), incident.getType(), incident.getStatus(),
            incident.getRouteId(), incident.getStopId(), incident.getReportedAt(), incident.getExpiresAt(), incident.getLatitude(), incident.getLongitude(), confirmations, flags);
    }
}
