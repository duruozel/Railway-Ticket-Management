package com.duru.railway.dataaccess;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.duru.railway.model.Reservation;
import com.duru.railway.model.ReservationStatus;
import com.duru.railway.model.Trip;
import com.duru.railway.model.TripSeat;
import com.duru.railway.model.User;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsByPnr(String pnr);

    Reservation findByPnr(String pnr);

    boolean existsByTripSeatTrip(Trip trip);

    List<Reservation> findByTripSeatAndStatus(TripSeat tripSeat, ReservationStatus status);

    List<Reservation> findByUserAndStatusInOrderByCreatedAtDesc(User user, List<ReservationStatus> statuses);

    List<Reservation> findByStatusInOrderByCreatedAtDesc(List<ReservationStatus> statuses);

    /*
     * Bu TC kimlik numarasının, verilen saat aralığıyla ÇAKIŞAN onaylı bir bileti var mı?
     * İki yolculuk çakışır: biri bitmeden diğeri başlıyorsa
     * (mevcut.kalkış < yeni.varış VE mevcut.varış > yeni.kalkış).
     */
    @Query("""
            select count(r) > 0 from Reservation r
            where r.passengerIdentityNumber = :identityNumber
              and r.status = :status
              and r.tripSeat.trip.departureTime < :arrival
              and r.tripSeat.trip.arrivalTime > :departure
            """)
    boolean existsOverlappingTicket(String identityNumber, ReservationStatus status,
                                    LocalDateTime departure, LocalDateTime arrival);
}
