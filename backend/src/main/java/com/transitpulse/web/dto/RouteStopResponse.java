package com.transitpulse.web.dto;

import com.transitpulse.domain.RouteStop;
import java.util.UUID;

public record RouteStopResponse(UUID routeId, String routeShortName, String routeLongName, String agencyName,
    UUID stopId, String stopName, double latitude, double longitude, int sequence, Integer distanceMeters) {
    public static RouteStopResponse of(RouteStop routeStop) {
        return new RouteStopResponse(routeStop.getRoute().getId(), routeStop.getRoute().getShortName(),
            routeStop.getRoute().getLongName(), routeStop.getRoute().getAgencyName(), routeStop.getStop().getId(),
            routeStop.getStop().getName(), routeStop.getStop().getLatitude(), routeStop.getStop().getLongitude(),
            routeStop.getSequence(), routeStop.getDistanceMeters());
    }
}
