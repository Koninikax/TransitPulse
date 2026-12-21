package com.transitpulse.web.dto;

import java.util.UUID;

public record SubscriptionRequest(UUID routeId, UUID stopId) {}
