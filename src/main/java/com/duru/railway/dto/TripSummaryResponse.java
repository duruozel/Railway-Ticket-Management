package com.duru.railway.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.duru.railway.model.TripSummary;

public record TripSummaryResponse(
        Long tripId,
        String train,
        String route,
        LocalDateTime departureTime,
        LocalDateTime arrivalTime,
        BigDecimal ticketPrice,
        long totalSeats,
        long soldSeats,
        String occupancy,
        long confirmedTickets,
        BigDecimal revenue) {

    public static TripSummaryResponse from(TripSummary summary) {
        long percent = summary.totalSeats() == 0 ? 0 : summary.soldSeats() * 100 / summary.totalSeats();

        return new TripSummaryResponse(
                summary.tripId(),
                summary.trainName() + " (" + summary.trainNumber() + ")",
                summary.departureStation() + " → " + summary.arrivalStation(),
                summary.departureTime(),
                summary.arrivalTime(),
                summary.ticketPrice(),
                summary.totalSeats(),
                summary.soldSeats(),
                "%" + percent,
                summary.confirmedTickets(),
                summary.revenue());
    }
}
