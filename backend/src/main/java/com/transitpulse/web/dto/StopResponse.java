package com.transitpulse.web.dto;

import com.transitpulse.domain.Stop;
import java.util.UUID;

public record StopResponse(UUID id, String stopId, String name, String description, String zoneId, double latitude, double longitude) {
    public static StopResponse of(Stop stop) { return new StopResponse(stop.getId(), stop.getStopId(), stop.getName(), stop.getDescription(), stop.getZoneId(), stop.getLatitude(), stop.getLongitude()); }
}
