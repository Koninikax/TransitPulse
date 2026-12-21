package com.transitpulse.web.dto;

import com.transitpulse.domain.Route;
import java.util.UUID;

public record RouteResponse(UUID id, String agencyId, String agencyName, String routeId, String shortName, String longName, String routeType) {
    public static RouteResponse of(Route route) { return new RouteResponse(route.getId(), route.getAgencyId(), route.getAgencyName(), route.getRouteId(), route.getShortName(), route.getLongName(), route.getRouteType()); }
}
