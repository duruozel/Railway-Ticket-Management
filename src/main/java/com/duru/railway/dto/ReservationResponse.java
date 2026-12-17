package com.duru.railway.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.duru.railway.model.Reservation;
import com.duru.railway.model.Trip;
import com.duru.railway.model.TripSeat;

public record ReservationResponse(
        Long id,
        String pnr,
        String status,
        String userEmail,
        String passengerFirstName,
        String passengerLastName,
        String passengerIdentityNumber,
        Long tripId,
        String trainName,
        String trainNumber,
        String departureStationName,
        String arrivalStationName,
        LocalDateTime departureTime,
        LocalDateTime arrivalTime,
        int seatNumber,
        BigDecimal price,
        LocalDateTime lockExpiresAt,
        LocalDateTime createdAt) {

    public static ReservationResponse from(Reservation reservation) {
        TripSeat seat = reservation.getTripSeat();
        Trip trip = seat.getTrip();

        return new ReservationResponse(
                reservation.getId(),
                reservation.getPnr(),
                reservation.getStatus().name(),
                reservation.getUser().getEmail(),
                reservation.getPassengerFirstName(),
                reservation.getPassengerLastName(),
                reservation.getPassengerIdentityNumber(),
                trip.getId(),
                trip.getTrain().getName(),
                trip.getTrain().getNumber(),
                trip.getDepartureStation().getName(),
                trip.getArrivalStation().getName(),
                trip.getDepartureTime(),
                trip.getArrivalTime(),
                seat.getSeatNumber(),
                reservation.getPrice(),
                seat.getLockExpiresAt(),
                reservation.getCreatedAt());
    }
}
