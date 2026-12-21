package com.transitpulse.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "trips")
public class Trip {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "route_id") private Route route;
    @Column(name = "service_id", nullable = false) private String serviceId;
    @Column(name = "trip_id", nullable = false, unique = true) private String tripId;
    @Column(name = "trip_headsign") private String tripHeadsign;
    @Column(name = "direction_id") private Integer directionId;
    @Column(name = "wheelchair_accessible") private Integer wheelchairAccessible;
    @Column(name = "start_date", nullable = false) private LocalDate startDate;
    @Column(name = "end_date", nullable = false) private LocalDate endDate;
    @Column(name = "monday", nullable = false) private boolean monday;
    @Column(name = "tuesday", nullable = false) private boolean tuesday;
    @Column(name = "wednesday", nullable = false) private boolean wednesday;
    @Column(name = "thursday", nullable = false) private boolean thursday;
    @Column(name = "friday", nullable = false) private boolean friday;
    @Column(name = "saturday", nullable = false) private boolean saturday;
    @Column(name = "sunday", nullable = false) private boolean sunday;
    public UUID getId() { return id; }
    public Route getRoute() { return route; }
    public String getServiceId() { return serviceId; }
    public String getTripId() { return tripId; }
    public String getTripHeadsign() { return tripHeadsign; }
    public Integer getDirectionId() { return directionId; }
    public Integer getWheelchairAccessible() { return wheelchairAccessible; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public boolean isMonday() { return monday; }
    public boolean isTuesday() { return tuesday; }
    public boolean isWednesday() { return wednesday; }
    public boolean isThursday() { return thursday; }
    public boolean isFriday() { return friday; }
    public boolean isSaturday() { return saturday; }
    public boolean isSunday() { return sunday; }
    public void setRoute(Route value) { route = value; }
    public void setServiceId(String value) { serviceId = value; }
    public void setTripId(String value) { tripId = value; }
    public void setTripHeadsign(String value) { tripHeadsign = value; }
    public void setDirectionId(Integer value) { directionId = value; }
    public void setWheelchairAccessible(Integer value) { wheelchairAccessible = value; }
    public void setStartDate(LocalDate value) { startDate = value; }
    public void setEndDate(LocalDate value) { endDate = value; }
    public void setMonday(boolean value) { monday = value; }
    public void setTuesday(boolean value) { tuesday = value; }
    public void setWednesday(boolean value) { wednesday = value; }
    public void setThursday(boolean value) { thursday = value; }
    public void setFriday(boolean value) { friday = value; }
    public void setSaturday(boolean value) { saturday = value; }
    public void setSunday(boolean value) { sunday = value; }
}
