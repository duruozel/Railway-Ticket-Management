package com.duru.railway.business.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.duru.railway.business.SeatService;
import com.duru.railway.business.exception.BusinessException;
import com.duru.railway.business.exception.NotFoundException;
import com.duru.railway.dataaccess.ReservationRepository;
import com.duru.railway.dataaccess.TripRepository;
import com.duru.railway.dataaccess.TripSeatRepository;
import com.duru.railway.dataaccess.UserRepository;
import com.duru.railway.dto.SeatLockResponse;
import com.duru.railway.dto.SeatResponse;
import com.duru.railway.model.Reservation;
import com.duru.railway.model.ReservationStatus;
import com.duru.railway.model.SeatStatus;
import com.duru.railway.model.Trip;
import com.duru.railway.model.TripSeat;
import com.duru.railway.model.User;

@Service
public class SeatServiceImpl implements SeatService {

    private static final int LOCK_MINUTES = 10;

    private final TripSeatRepository tripSeatRepository;
    private final TripRepository tripRepository;
    private final UserRepository userRepository;
    private final ReservationRepository reservationRepository;

    public SeatServiceImpl(TripSeatRepository tripSeatRepository, TripRepository tripRepository,
                           UserRepository userRepository, ReservationRepository reservationRepository) {
        this.tripSeatRepository = tripSeatRepository;
        this.tripRepository = tripRepository;
        this.userRepository = userRepository;
        this.reservationRepository = reservationRepository;
    }

    @Override
    public List<SeatResponse> getSeats(Long tripId, String userEmail) {
        Trip trip = tripRepository.findById(tripId).orElse(null);
        if (trip == null) {
            throw new NotFoundException("Sefer bulunamadı: " + tripId);
        }
        User user = userRepository.findByEmail(userEmail);
        LocalDateTime now = LocalDateTime.now();

        List<SeatResponse> responses = new ArrayList<>();
        for (TripSeat seat : tripSeatRepository.findByTripOrderBySeatNumberAsc(trip)) {
            String status;
            if (seat.isLockedBy(user, now)) {
                status = "MINE";
            } else if (seat.canBeLockedBy(user, now)) {
                status = "AVAILABLE";
            } else {
                status = "TAKEN";
            }
            responses.add(new SeatResponse(seat.getId(), seat.getSeatNumber(), status));
        }
        return responses;
    }

    /*
     * Eşzamanlı koltuk kilitleme.
     * findWithLockById, koltuk satırını veritabanında kilitler (SELECT ... FOR UPDATE).
     * İki kullanıcı aynı anda aynı koltuğa tıklarsa, ikincinin sorgusu birincinin
     * transaction'ı bitene kadar BEKLER. Birinci kilidi koyup çıktığında ikinci
     * koltuğu "kilitli" görür ve hata alır. Böylece bir koltuk asla iki kişiye verilmez.
     */
    @Override
    @Transactional
    public SeatLockResponse lockSeat(Long seatId, String userEmail) {
        User user = userRepository.findByEmail(userEmail);
        LocalDateTime now = LocalDateTime.now();

        TripSeat seat = tripSeatRepository.findWithLockById(seatId);
        if (seat == null) {
            throw new NotFoundException("Koltuk bulunamadı: " + seatId);
        }
        if (seat.getTrip().hasDeparted(now)) {
            throw new BusinessException("Bu sefer kalkmış, koltuk seçilemez.");
        }
        if (!seat.canBeLockedBy(user, now)) {
            throw new BusinessException("Bu koltuk şu anda başka bir yolcu tarafından seçilmiş.");
        }

        // Kullanıcının elinde başka kilitli koltuk varsa bırak (aynı anda tek koltuk)
        for (TripSeat otherSeat : tripSeatRepository.findByLockedByAndStatus(user, SeatStatus.LOCKED)) {
            if (!otherSeat.getId().equals(seat.getId())) {
                releaseSeat(otherSeat);
            }
        }

        seat.lock(user, now.plusMinutes(LOCK_MINUTES));
        tripSeatRepository.save(seat);

        return new SeatLockResponse(seat.getId(), seat.getSeatNumber(), seat.getLockExpiresAt());
    }

    // Arka plan işi tarafından düzenli olarak çağrılır
    @Override
    @Transactional
    public int releaseExpiredLocks() {
        List<TripSeat> expiredSeats = tripSeatRepository
                .findByStatusAndLockExpiresAtBefore(SeatStatus.LOCKED, LocalDateTime.now());

        for (TripSeat seat : expiredSeats) {
            releaseSeat(seat);
        }
        return expiredSeats.size();
    }

    // Koltuğu serbest bırakır ve o koltuk için ödeme bekleyen rezervasyonu başarısız sayar
    private void releaseSeat(TripSeat seat) {
        for (Reservation reservation : reservationRepository.findByTripSeatAndStatus(seat, ReservationStatus.PENDING_PAYMENT)) {
            reservation.markFailed();
            reservationRepository.save(reservation);
        }
        seat.release();
        tripSeatRepository.save(seat);
    }
}
