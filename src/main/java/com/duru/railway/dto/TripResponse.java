package com.duru.railway.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.duru.railway.model.Trip;

public record TripResponse(
        Long id,
        Long trainId,
        String trainName,
        String trainNumber,
        Long departureStationId,
        String departureStationName,
        Long arrivalStationId,
        String arrivalStationName,
        LocalDateTime departureTime,
        LocalDateTime arrivalTime,
        BigDecimal price,
        int totalSeats,
        long availableSeats) {

    public static TripResponse from(Trip trip, long availableSeats) {
        return new TripResponse(
                trip.getId(),
                trip.getTrain().getId(),
                trip.getTrain().getName(),
                trip.getTrain().getNumber(),
                trip.getDepartureStation().getId(),
                trip.getDepartureStation().getName(),
                trip.getArrivalStation().getId(),
                trip.getArrivalStation().getName(),
                trip.getDepartureTime(),
                trip.getArrivalTime(),
                trip.getPrice(),
                trip.getTrain().getSeatCount(),
                availableSeats);
    }
}
