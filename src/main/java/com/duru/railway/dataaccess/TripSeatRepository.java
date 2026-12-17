package com.duru.railway.dataaccess;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import com.duru.railway.model.SeatStatus;
import com.duru.railway.model.Trip;
import com.duru.railway.model.TripSeat;
import com.duru.railway.model.User;

import jakarta.persistence.LockModeType;

public interface TripSeatRepository extends JpaRepository<TripSeat, Long> {

    List<TripSeat> findByTripOrderBySeatNumberAsc(Trip trip);

    // SELECT ... FOR UPDATE: transaction bitene kadar bu satırı başka kimse okuyup değiştiremez
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    TripSeat findWithLockById(Long id);

    List<TripSeat> findByLockedByAndStatus(User user, SeatStatus status);

    List<TripSeat> findByStatusAndLockExpiresAtBefore(SeatStatus status, LocalDateTime time);

    /*
     * Tüm seferlerin boş koltuk sayısını TEK sorguda getirir.
     * Her sefer için ayrı sorgu atmak (2000 sefer = 4000 sorgu) liste sayfasını çok yavaşlatıyordu.
     * Boş = AVAILABLE olanlar + kilit süresi dolmuş LOCKED olanlar.
     */
    @Query("""
            select new com.duru.railway.dataaccess.AvailableSeatCount(s.trip.id, count(s))
            from TripSeat s
            where s.status = :available or (s.status = :locked and s.lockExpiresAt < :now)
            group by s.trip.id
            """)
    List<AvailableSeatCount> countAvailableSeatsPerTrip(SeatStatus available, SeatStatus locked, LocalDateTime now);

    long countByTripAndStatus(Trip trip, SeatStatus status);

    long countByTripAndStatusAndLockExpiresAtBefore(Trip trip, SeatStatus status, LocalDateTime time);

    void deleteByTrip(Trip trip);
}
