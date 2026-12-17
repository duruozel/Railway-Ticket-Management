package com.duru.railway.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TripRequest(
        @NotNull Long trainId,
        @NotNull Long departureStationId,
        @NotNull Long arrivalStationId,
        @NotNull LocalDateTime departureTime,
        @NotNull LocalDateTime arrivalTime,
        @NotNull @Positive BigDecimal price) {
}
