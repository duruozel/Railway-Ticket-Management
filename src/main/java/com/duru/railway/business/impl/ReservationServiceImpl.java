package com.duru.railway.business.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.duru.railway.business.PaymentService;
import com.duru.railway.business.PnrGenerator;
import com.duru.railway.business.ReservationService;
import com.duru.railway.business.exception.BusinessException;
import com.duru.railway.business.exception.NotFoundException;
import com.duru.railway.dataaccess.ReservationRepository;
import com.duru.railway.dataaccess.TripSeatRepository;
import com.duru.railway.dataaccess.UserRepository;
import com.duru.railway.dto.PaymentRequest;
import com.duru.railway.dto.ReservationRequest;
import com.duru.railway.dto.ReservationResponse;
import com.duru.railway.dto.TicketLookupResponse;
import com.duru.railway.model.Reservation;
import com.duru.railway.model.ReservationStatus;
import com.duru.railway.model.Trip;
import com.duru.railway.model.TripSeat;
import com.duru.railway.model.User;

@Service
public class ReservationServiceImpl implements ReservationService {

    // "Biletler" = onaylanmış veya iptal edilmiş rezervasyonlar
    private static final List<ReservationStatus> TICKET_STATUSES =
            List.of(ReservationStatus.CONFIRMED, ReservationStatus.CANCELLED);

    private final ReservationRepository reservationRepository;
    private final TripSeatRepository tripSeatRepository;
    private final UserRepository userRepository;
    private final PaymentService paymentService;
    private final PnrGenerator pnrGenerator;

    public ReservationServiceImpl(ReservationRepository reservationRepository,
                                  TripSeatRepository tripSeatRepository,
                                  UserRepository userRepository,
                                  PaymentService paymentService,
                                  PnrGenerator pnrGenerator) {
        this.reservationRepository = reservationRepository;
        this.tripSeatRepository = tripSeatRepository;
        this.userRepository = userRepository;
        this.paymentService = paymentService;
        this.pnrGenerator = pnrGenerator;
    }

    // Yolcu bilgileri girilir, rezervasyon "ödeme bekliyor" durumunda oluşur
    @Override
    @Transactional
    public ReservationResponse create(ReservationRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail);
        TripSeat seat = tripSeatRepository.findWithLockById(request.seatId());

        if (seat == null) {
            throw new NotFoundException("Koltuk bulunamadı: " + request.seatId());
        }
        if (!seat.isLockedBy(user, LocalDateTime.now())) {
            throw new BusinessException("Koltuk kilidinin süresi dolmuş. Lütfen koltuğu tekrar seçin.");
        }
        checkNoOverlappingTicket(request.passengerIdentityNumber(), seat.getTrip());

        // Aynı koltuk için yarım kalmış eski bir rezervasyon varsa geçersiz say
        for (Reservation old : reservationRepository.findByTripSeatAndStatus(seat, ReservationStatus.PENDING_PAYMENT)) {
            old.markFailed();
            reservationRepository.save(old);
        }

        Reservation reservation = new Reservation(user, seat,
                request.passengerFirstName().trim(),
                request.passengerLastName().trim(),
                request.passengerIdentityNumber(),
                LocalDateTime.now());

        return ReservationResponse.from(reservationRepository.save(reservation));
    }

    @Override
    public ReservationResponse getMyReservation(Long id, String userEmail) {
        User user = userRepository.findByEmail(userEmail);
        return ReservationResponse.from(findOwnReservation(id, user));
    }

    /*
     * Ödeme simülasyonu.
     * Başarılı: PNR üretilir, rezervasyon onaylanır, koltuk satıldı olur.
     * Başarısız: rezervasyon başarısız sayılır, koltuk tekrar satışa açılır.
     */
    @Override
    @Transactional
    public ReservationResponse pay(Long id, PaymentRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail);
        Reservation reservation = findOwnReservation(id, user);

        if (reservation.getStatus() != ReservationStatus.PENDING_PAYMENT) {
            throw new BusinessException("Bu rezervasyon için ödeme yapılamaz.");
        }

        TripSeat seat = tripSeatRepository.findWithLockById(reservation.getTripSeat().getId());
        if (!seat.isLockedBy(user, LocalDateTime.now())) {
            throw new BusinessException("10 dakikalık süre doldu, koltuk serbest bırakıldı. Lütfen tekrar seçin.");
        }

        // Form ile ödeme arasında aynı yolcuya başka bilet alınmış olabilir, tekrar kontrol et
        checkNoOverlappingTicket(reservation.getPassengerIdentityNumber(), seat.getTrip());

        boolean paid = paymentService.pay(request, reservation.getPrice());

        if (paid) {
            reservation.confirm(generateUniquePnr());
            seat.markSold();
        } else {
            reservation.markFailed();
            seat.release();
        }

        tripSeatRepository.save(seat);
        return ReservationResponse.from(reservationRepository.save(reservation));
    }

    @Override
    public List<ReservationResponse> getMyTickets(String userEmail) {
        User user = userRepository.findByEmail(userEmail);
        return toResponses(reservationRepository.findByUserAndStatusInOrderByCreatedAtDesc(user, TICKET_STATUSES));
    }

    // Yolcu sadece kendi biletini ve sadece sefer kalkmadan önce iptal edebilir
    @Override
    @Transactional
    public ReservationResponse cancelMyTicket(Long id, String userEmail) {
        User user = userRepository.findByEmail(userEmail);
        Reservation reservation = findOwnReservation(id, user);

        if (reservation.getTripSeat().getTrip().hasDeparted(LocalDateTime.now())) {
            throw new BusinessException("Sefer saati geçtiği için bilet iptal edilemez.");
        }
        return cancel(reservation);
    }

    @Override
    public List<ReservationResponse> getAllTickets() {
        return toResponses(reservationRepository.findByStatusInOrderByCreatedAtDesc(TICKET_STATUSES));
    }

    @Override
    @Transactional
    public ReservationResponse cancelByAdmin(Long id) {
        Reservation reservation = reservationRepository.findById(id).orElse(null);
        if (reservation == null) {
            throw new NotFoundException("Rezervasyon bulunamadı: " + id);
        }
        return cancel(reservation);
    }

    // İptal: bilet iptal edilir, koltuk tekrar satışa açılır
    private ReservationResponse cancel(Reservation reservation) {
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new BusinessException("Sadece onaylanmış biletler iptal edilebilir.");
        }

        reservation.cancel();
        TripSeat seat = reservation.getTripSeat();
        seat.release();

        tripSeatRepository.save(seat);
        return ReservationResponse.from(reservationRepository.save(reservation));
    }

    // Başka bir kullanıcının rezervasyonu "bulunamadı" gibi davranır, varlığı bile belli edilmez
    private Reservation findOwnReservation(Long id, User user) {
        Reservation reservation = reservationRepository.findById(id).orElse(null);
        if (reservation == null || !reservation.belongsTo(user)) {
            throw new NotFoundException("Rezervasyon bulunamadı: " + id);
        }
        return reservation;
    }

    private String generateUniquePnr() {
        String pnr = pnrGenerator.generate();
        while (reservationRepository.existsByPnr(pnr)) {
            pnr = pnrGenerator.generate();
        }
        return pnr;
    }

    private List<ReservationResponse> toResponses(List<Reservation> reservations) {
        List<ReservationResponse> responses = new ArrayList<>();
        for (Reservation reservation : reservations) {
            responses.add(ReservationResponse.from(reservation));
        }
        return responses;
    }

    /*
     * Giriş yapmadan PNR + soyadı ile bilet sorgulama.
     * İkisi birden doğru olmalı; PNR'ı tahmin eden biri soyadını bilmeden bilete ulaşamaz.
     * Yanlış bilgide "PNR yok" mu "soyad yanlış" mı olduğunu söylemiyoruz (bilgi sızdırmamak için).
     */
    @Override
    public TicketLookupResponse lookupByPnr(String pnr, String lastName) {
        Locale turkish = Locale.forLanguageTag("tr");
        Reservation reservation = reservationRepository.findByPnr(pnr.trim().toUpperCase(turkish));

        boolean found = reservation != null
                && TICKET_STATUSES.contains(reservation.getStatus())
                && reservation.getPassengerLastName().toUpperCase(turkish)
                        .equals(lastName.trim().toUpperCase(turkish));

        if (!found) {
            throw new NotFoundException("Bu PNR ve soyadı ile eşleşen bilet bulunamadı.");
        }
        return TicketLookupResponse.from(reservation);
    }

    /*
     * Aynı kişi (TC kimlik no ile tanınır, isim değil) aynı anda iki trende olamaz.
     * Saatleri çakışan onaylı bileti varsa yeni bilete izin vermiyoruz.
     */
    private void checkNoOverlappingTicket(String identityNumber, Trip trip) {
        boolean overlaps = reservationRepository.existsOverlappingTicket(identityNumber,
                ReservationStatus.CONFIRMED, trip.getDepartureTime(), trip.getArrivalTime());
        if (overlaps) {
            throw new BusinessException("Bu yolcunun aynı saatlerde başka bir bileti var. "
                    + "Bir kişi aynı anda iki seferde yolculuk yapamaz.");
        }
    }
}
