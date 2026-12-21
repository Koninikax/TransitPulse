package com.transitpulse.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "stop_times")
public class StopTime {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "trip_id") private Trip trip;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "stop_id") private Stop stop;
    @Column(nullable = false) private int sequence;
    private LocalDate serviceDate;
    private LocalTime arrivalTime;
    private LocalTime departureTime;
    @Column(name = "pickup_type", nullable = false) private int pickupType = 0;
    @Column(name = "drop_off_type", nullable = false) private int dropOffType = 0;
    @Column(name = "shape_dist_traveled") private Double shapeDistTraveled;
    public UUID getId() { return id; }
    public Trip getTrip() { return trip; }
    public Stop getStop() { return stop; }
    public int getSequence() { return sequence; }
    public LocalDate getServiceDate() { return serviceDate; }
    public LocalTime getArrivalTime() { return arrivalTime; }
    public LocalTime getDepartureTime() { return departureTime; }
    public int getPickupType() { return pickupType; }
    public int getDropOffType() { return dropOffType; }
    public Double getShapeDistTraveled() { return shapeDistTraveled; }
    public void setTrip(Trip value) { trip = value; }
    public void setStop(Stop value) { stop = value; }
    public void setSequence(int value) { sequence = value; }
    public void setServiceDate(LocalDate value) { serviceDate = value; }
    public void setArrivalTime(LocalTime value) { arrivalTime = value; }
    public void setDepartureTime(LocalTime value) { departureTime = value; }
    public void setPickupType(int value) { pickupType = value; }
    public void setDropOffType(int value) { dropOffType = value; }
    public void setShapeDistTraveled(Double value) { shapeDistTraveled = value; }
}
