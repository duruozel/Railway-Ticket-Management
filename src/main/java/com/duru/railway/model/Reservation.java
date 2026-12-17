package com.duru.railway.model;

import java.math.BigDecimal;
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
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Ödeme başarılı olunca verilir, o zamana kadar null
    @Column(unique = true)
    private String pnr;

    @ManyToOne(optional = false)
    private User user;

    @ManyToOne(optional = false)
    private TripSeat tripSeat;

    @Column(nullable = false)
    private String passengerFirstName;

    @Column(nullable = false)
    private String passengerLastName;

    @Column(nullable = false)
    private String passengerIdentityNumber;

    @Column(nullable = false)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected Reservation() {
    }

    public Reservation(User user, TripSeat tripSeat, String passengerFirstName, String passengerLastName,
                       String passengerIdentityNumber, LocalDateTime createdAt) {
        this.user = user;
        this.tripSeat = tripSeat;
        this.passengerFirstName = passengerFirstName;
        this.passengerLastName = passengerLastName;
        this.passengerIdentityNumber = passengerIdentityNumber;
        this.price = tripSeat.getTrip().getPrice();
        this.status = ReservationStatus.PENDING_PAYMENT;
        this.createdAt = createdAt;
    }

    public void confirm(String pnr) {
        this.pnr = pnr;
        this.status = ReservationStatus.CONFIRMED;
    }

    public void markFailed() {
        this.status = ReservationStatus.FAILED;
    }

    public void cancel() {
        this.status = ReservationStatus.CANCELLED;
    }

    public boolean belongsTo(User user) {
        return this.user.getId().equals(user.getId());
    }

    public Long getId() {
        return id;
    }

    public String getPnr() {
        return pnr;
    }

    public User getUser() {
        return user;
    }

    public TripSeat getTripSeat() {
        return tripSeat;
    }

    public String getPassengerFirstName() {
        return passengerFirstName;
    }

    public String getPassengerLastName() {
        return passengerLastName;
    }

    public String getPassengerIdentityNumber() {
        return passengerIdentityNumber;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
