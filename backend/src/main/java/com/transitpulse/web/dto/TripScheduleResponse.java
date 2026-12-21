package com.transitpulse.web.dto;

import com.transitpulse.domain.StopTime;
import java.util.UUID;

public record TripScheduleResponse(UUID stopId, String stopName, int sequence, String arrivalTime,
    String departureTime, int pickupType, int dropOffType) {
    public static TripScheduleResponse of(StopTime stopTime) {
        return new TripScheduleResponse(stopTime.getStop().getId(), stopTime.getStop().getName(),
            stopTime.getSequence(), stopTime.getArrivalTime(), stopTime.getDepartureTime(),
            stopTime.getPickupType(), stopTime.getDropOffType());
    }
}
