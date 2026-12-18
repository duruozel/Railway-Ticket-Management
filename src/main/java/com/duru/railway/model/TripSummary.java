package com.duru.railway.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// trip_summary_view'daki bir satır. Entity değil: sadece okunur (View'a yazılmaz).
public record TripSummary(
        Long tripId,
        String trainName,
        String trainNumber,
        String departureStation,
        String arrivalStation,
        LocalDateTime departureTime,
        LocalDateTime arrivalTime,
        BigDecimal ticketPrice,
        long totalSeats,
        long soldSeats,
        long confirmedTickets,
        BigDecimal revenue) {
}
