package com.duru.railway.dataaccess;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.duru.railway.model.Station;
import com.duru.railway.model.Train;
import com.duru.railway.model.Trip;

public interface TripRepository extends JpaRepository<Trip, Long> {

    List<Trip> findAllByOrderByDepartureTimeAsc();

    // Kalkış istasyonu, varış istasyonu ve iki zaman arasında kalkan seferler
    List<Trip> findByDepartureStationIdAndArrivalStationIdAndDepartureTimeBetweenOrderByDepartureTimeAsc(
            Long departureStationId, Long arrivalStationId, LocalDateTime start, LocalDateTime end);

    boolean existsByTrain(Train train);

    boolean existsByDepartureStationOrArrivalStation(Station departureStation, Station arrivalStation);
}
