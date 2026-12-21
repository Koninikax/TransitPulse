package com.transitpulse.web.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

public record CreateIncidentRequest(
    @NotBlank String title,
    @NotBlank @Size(max = 2000) String description,
    @NotNull String type,
    UUID routeId,
    UUID stopId,
    BigDecimal latitude,
    BigDecimal longitude
) {}
