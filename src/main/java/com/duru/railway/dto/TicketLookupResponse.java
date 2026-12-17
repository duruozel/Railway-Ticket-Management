package com.duru.railway.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.duru.railway.model.Reservation;
import com.duru.railway.model.Trip;
import com.duru.railway.model.TripSeat;

/*
 * Giriş yapmadan PNR ile sorgulanan bilet bilgisi.
 * ReservationResponse'tan farklı olarak TC kimlik no ve e-posta YOK:
 * herkese açık bir uçta kişisel veri göstermiyoruz.
 */
public record TicketLookupResponse(
        String pnr,
        String status,
        String passengerFirstName,
        String passengerLastName,
        String trainName,
        String trainNumber,
        String departureStationName,
        String arrivalStationName,
        LocalDateTime departureTime,
        LocalDateTime arrivalTime,
        int seatNumber,
        BigDecimal price) {

    public static TicketLookupResponse from(Reservation reservation) {
        TripSeat seat = reservation.getTripSeat();
        Trip trip = seat.getTrip();

        return new TicketLookupResponse(
                reservation.getPnr(),
                reservation.getStatus().name(),
                reservation.getPassengerFirstName(),
                reservation.getPassengerLastName(),
                trip.getTrain().getName(),
                trip.getTrain().getNumber(),
                trip.getDepartureStation().getName(),
                trip.getArrivalStation().getName(),
                trip.getDepartureTime(),
                trip.getArrivalTime(),
                seat.getSeatNumber(),
                reservation.getPrice());
    }
}
