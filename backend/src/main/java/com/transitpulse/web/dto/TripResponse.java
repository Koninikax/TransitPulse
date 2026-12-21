package com.transitpulse.web.dto;

import com.transitpulse.domain.Trip;
import java.time.LocalDate;
import java.util.UUID;

public record TripResponse(UUID id, String tripId, String tripHeadsign, Integer directionId,
    LocalDate startDate, LocalDate endDate, String serviceDays) {
    public static TripResponse of(Trip trip) {
        StringBuilder days = new StringBuilder();
        if (trip.isMonday()) days.append("Mon ");
        if (trip.isTuesday()) days.append("Tue ");
        if (trip.isWednesday()) days.append("Wed ");
        if (trip.isThursday()) days.append("Thu ");
        if (trip.isFriday()) days.append("Fri ");
        if (trip.isSaturday()) days.append("Sat ");
        if (trip.isSunday()) days.append("Sun ");
        return new TripResponse(trip.getId(), trip.getTripId(), trip.getTripHeadsign(), trip.getDirectionId(),
            trip.getStartDate(), trip.getEndDate(), days.toString().trim());
    }
}
