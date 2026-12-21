package com.transitpulse.web.dto;

import com.transitpulse.domain.Incident;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record IncidentResponse(UUID id, String title, String description, Incident.Type type, Incident.Status status,
    UUID routeId, UUID stopId, String routeName, String stopName, Instant reportedAt, Instant expiresAt,
    BigDecimal latitude, BigDecimal longitude, long confirmations, long flags) {
    public static IncidentResponse of(Incident incident, long confirmations, long flags) {
        return of(incident, confirmations, flags, null, null);
    }
    public static IncidentResponse of(Incident incident, long confirmations, long flags, String routeName, String stopName) {
        return new IncidentResponse(incident.getId(), incident.getTitle(), incident.getDescription(), incident.getType(), incident.getStatus(),
            incident.getRouteId(), incident.getStopId(), routeName, stopName, incident.getReportedAt(), incident.getExpiresAt(),
            incident.getLatitude(), incident.getLongitude(), confirmations, flags);
    }
}
