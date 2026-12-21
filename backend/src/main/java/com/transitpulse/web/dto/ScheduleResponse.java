package com.transitpulse.web.dto;

import com.transitpulse.domain.StopTime;

public record ScheduleResponse(String stopName, int sequence, String arrivalTime, String departureTime) {
    public static ScheduleResponse of(StopTime stopTime) {
        return new ScheduleResponse(stopTime.getStop().getName(), stopTime.getSequence(), stopTime.getArrivalTime(), stopTime.getDepartureTime());
    }
}
