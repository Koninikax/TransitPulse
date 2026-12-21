package com.transitpulse.web.dto;

import com.transitpulse.domain.StopTime;
import java.time.LocalTime;

public record ScheduleResponse(String stopName, int sequence, LocalTime arrivalTime, LocalTime departureTime) {
    public static ScheduleResponse of(StopTime stopTime) {
        return new ScheduleResponse(stopTime.getStop().getName(), stopTime.getSequence(), stopTime.getArrivalTime(), stopTime.getDepartureTime());
    }
}
