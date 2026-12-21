package com.transitpulse.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "calendar_dates")
public class CalendarDate {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name = "service_id", nullable = false) private String serviceId;
    @Column(nullable = false) private int date;
    private String exceptionType;
    public UUID getId() { return id; }
    public String getServiceId() { return serviceId; }
    public int getDate() { return date; }
    public String getExceptionType() { return exceptionType; }
    public void setServiceId(String value) { serviceId = value; }
    public void setDate(int value) { date = value; }
    public void setExceptionType(String value) { exceptionType = value; }
}
