package com.transitpulse.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "routes")
public class Route {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false) private String agencyId;
    @Column(nullable = false) private String agencyName;
    @Column(nullable = false) private String routeId;
    @Column(nullable = false) private String shortName;
    @Column(nullable = false) private String longName;
    private String routeType;
    private Integer routeColor;
    private Integer textColor;
    @Column(nullable = false) private Instant createdAt = Instant.now();
    public UUID getId() { return id; }
    public String getAgencyId() { return agencyId; }
    public String getAgencyName() { return agencyName; }
    public String getRouteId() { return routeId; }
    public String getShortName() { return shortName; }
    public String getLongName() { return longName; }
    public String getRouteType() { return routeType; }
    public Integer getRouteColor() { return routeColor; }
    public Integer getTextColor() { return textColor; }
    public Instant getCreatedAt() { return createdAt; }
    public void setAgencyId(String value) { agencyId = value; }
    public void setAgencyName(String value) { agencyName = value; }
    public void setRouteId(String value) { routeId = value; }
    public void setShortName(String value) { shortName = value; }
    public void setLongName(String value) { longName = value; }
    public void setRouteType(String value) { routeType = value; }
    public void setRouteColor(Integer value) { routeColor = value; }
    public void setTextColor(Integer value) { textColor = value; }
    public BigDecimal getDummy() { return null; }
}
