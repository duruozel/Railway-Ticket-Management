package com.duru.railway.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "trip_seats")
public class TripSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Trip trip;

    @Column(nullable = false)
    private int seatNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatStatus status;

    // Koltuğu kilitleyen kullanıcı (kilit yoksa null)
    @ManyToOne
    private User lockedBy;

    // Kilidin biteceği zaman (kilit yoksa null)
    private LocalDateTime lockExpiresAt;

    protected TripSeat() {
    }

    public TripSeat(Trip trip, int seatNumber) {
        this.trip = trip;
        this.seatNumber = seatNumber;
        this.status = SeatStatus.AVAILABLE;
    }

    // Süresi dolmuş bir kilit, kilit yokmuş gibi kabul edilir
    public boolean isLockExpired(LocalDateTime now) {
        return status == SeatStatus.LOCKED && lockExpiresAt.isBefore(now);
    }

    public boolean isLockedBy(User user, LocalDateTime now) {
        return status == SeatStatus.LOCKED
                && !isLockExpired(now)
                && lockedBy.getId().equals(user.getId());
    }

    // Bu kullanıcı koltuğu seçebilir mi?
    public boolean canBeLockedBy(User user, LocalDateTime now) {
        return status == SeatStatus.AVAILABLE || isLockExpired(now) || isLockedBy(user, now);
    }

    public void lock(User user, LocalDateTime expiresAt) {
        this.status = SeatStatus.LOCKED;
        this.lockedBy = user;
        this.lockExpiresAt = expiresAt;
    }

    public void release() {
        this.status = SeatStatus.AVAILABLE;
        this.lockedBy = null;
        this.lockExpiresAt = null;
    }

    public void markSold() {
        this.status = SeatStatus.SOLD;
        this.lockedBy = null;
        this.lockExpiresAt = null;
    }

    public Long getId() {
        return id;
    }

    public Trip getTrip() {
        return trip;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public SeatStatus getStatus() {
        return status;
    }

    public User getLockedBy() {
        return lockedBy;
    }

    public LocalDateTime getLockExpiresAt() {
        return lockExpiresAt;
    }
}
