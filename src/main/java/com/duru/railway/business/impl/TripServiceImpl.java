package com.duru.railway.business.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.duru.railway.business.TripService;
import com.duru.railway.business.exception.BusinessException;
import com.duru.railway.business.exception.NotFoundException;
import com.duru.railway.dataaccess.AvailableSeatCount;
import com.duru.railway.dataaccess.ReservationRepository;
import com.duru.railway.dataaccess.StationRepository;
import com.duru.railway.dataaccess.TrainRepository;
import com.duru.railway.dataaccess.TripRepository;
import com.duru.railway.dataaccess.TripSeatRepository;
import com.duru.railway.dto.TripRequest;
import com.duru.railway.dto.TripResponse;
import com.duru.railway.model.SeatStatus;
import com.duru.railway.model.Station;
import com.duru.railway.model.Train;
import com.duru.railway.model.Trip;
import com.duru.railway.model.TripSeat;

@Service
public class TripServiceImpl implements TripService {

    private final TripRepository tripRepository;
    private final TripSeatRepository tripSeatRepository;
    private final TrainRepository trainRepository;
    private final StationRepository stationRepository;
    private final ReservationRepository reservationRepository;

    public TripServiceImpl(TripRepository tripRepository, TripSeatRepository tripSeatRepository,
                           TrainRepository trainRepository, StationRepository stationRepository,
                           ReservationRepository reservationRepository) {
        this.tripRepository = tripRepository;
        this.tripSeatRepository = tripSeatRepository;
        this.trainRepository = trainRepository;
        this.stationRepository = stationRepository;
        this.reservationRepository = reservationRepository;
    }

    @Override
    public List<TripResponse> getAll() {
        List<Trip> trips = tripRepository.findAllByOrderByDepartureTimeAsc();
        return toResponses(trips);
    }

    @Override
    public TripResponse getById(Long id) {
        Trip trip = findTrip(id);
        return TripResponse.from(trip, countAvailableSeats(trip));
    }

    // Sefer ve koltukları birlikte oluşur: biri başarısız olursa hiçbiri kaydedilmez
    @Override
    @Transactional
    public TripResponse create(TripRequest request) {
        validateTimesAndStations(request);

        Train train = trainRepository.findById(request.trainId()).orElse(null);
        if (train == null) {
            throw new NotFoundException("Tren bulunamadı: " + request.trainId());
        }
        if (request.departureTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("Geçmiş bir tarihe sefer eklenemez.");
        }

        Trip trip = new Trip(train,
                findStation(request.departureStationId()),
                findStation(request.arrivalStationId()),
                request.departureTime(),
                request.arrivalTime(),
                request.price());
        tripRepository.save(trip);

        // Trenin koltuk sayısı kadar koltuk otomatik olarak satışa açılır
        List<TripSeat> seats = new ArrayList<>();
        for (int seatNumber = 1; seatNumber <= train.getSeatCount(); seatNumber++) {
            seats.add(new TripSeat(trip, seatNumber));
        }
        tripSeatRepository.saveAll(seats);

        return TripResponse.from(trip, seats.size());
    }

    // Tren değiştirilemez, çünkü koltuklar o trene göre oluşturuldu
    @Override
    public TripResponse update(Long id, TripRequest request) {
        Trip trip = findTrip(id);
        validateTimesAndStations(request);

        if (!trip.getTrain().getId().equals(request.trainId())) {
            throw new BusinessException("Seferin treni değiştirilemez. Seferi silip yeniden oluşturun.");
        }

        trip.update(findStation(request.departureStationId()),
                findStation(request.arrivalStationId()),
                request.departureTime(),
                request.arrivalTime(),
                request.price());
        tripRepository.save(trip);

        return TripResponse.from(trip, countAvailableSeats(trip));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Trip trip = findTrip(id);

        if (reservationRepository.existsByTripSeatTrip(trip)) {
            throw new BusinessException("Bu sefere ait rezervasyonlar olduğu için silinemez.");
        }

        tripSeatRepository.deleteByTrip(trip);
        tripRepository.delete(trip);
    }

    @Override
    public List<TripResponse> search(Long departureStationId, Long arrivalStationId, LocalDate date) {
        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();

        List<Trip> trips = tripRepository
                .findByDepartureStationIdAndArrivalStationIdAndDepartureTimeBetweenOrderByDepartureTimeAsc(
                        departureStationId, arrivalStationId, dayStart, dayEnd);

        // Kalkmış seferleri gösterme
        LocalDateTime now = LocalDateTime.now();
        List<Trip> upcoming = new ArrayList<>();
        for (Trip trip : trips) {
            if (!trip.hasDeparted(now)) {
                upcoming.add(trip);
            }
        }
        return toResponses(upcoming);
    }

    // Boş koltuk = durumu AVAILABLE olanlar + kilidinin süresi dolmuş olanlar
    private long countAvailableSeats(Trip trip) {
        long available = tripSeatRepository.countByTripAndStatus(trip, SeatStatus.AVAILABLE);
        long expiredLocks = tripSeatRepository.countByTripAndStatusAndLockExpiresAtBefore(
                trip, SeatStatus.LOCKED, LocalDateTime.now());
        return available + expiredLocks;
    }

    private List<TripResponse> toResponses(List<Trip> trips) {
        // Boş koltuk sayılarını tek sorguda alıp sefer id'sine göre bir Map'e koyuyoruz
        Map<Long, Long> availableByTrip = new HashMap<>();
        for (AvailableSeatCount row : tripSeatRepository.countAvailableSeatsPerTrip(
                SeatStatus.AVAILABLE, SeatStatus.LOCKED, LocalDateTime.now())) {
            availableByTrip.put(row.tripId(), row.count());
        }

        List<TripResponse> responses = new ArrayList<>();
        for (Trip trip : trips) {
            long available = availableByTrip.getOrDefault(trip.getId(), 0L);
            responses.add(TripResponse.from(trip, available));
        }
        return responses;
    }

    private void validateTimesAndStations(TripRequest request) {
        if (request.departureStationId().equals(request.arrivalStationId())) {
            throw new BusinessException("Kalkış ve varış istasyonu aynı olamaz.");
        }
        if (!request.arrivalTime().isAfter(request.departureTime())) {
            throw new BusinessException("Varış zamanı kalkış zamanından sonra olmalı.");
        }
    }

    private Trip findTrip(Long id) {
        Trip trip = tripRepository.findById(id).orElse(null);
        if (trip == null) {
            throw new NotFoundException("Sefer bulunamadı: " + id);
        }
        return trip;
    }

    private Station findStation(Long id) {
        Station station = stationRepository.findById(id).orElse(null);
        if (station == null) {
            throw new NotFoundException("İstasyon bulunamadı: " + id);
        }
        return station;
    }
}
