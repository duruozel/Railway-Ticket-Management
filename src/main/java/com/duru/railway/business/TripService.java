package com.duru.railway.business;

import java.time.LocalDate;
import java.util.List;

import com.duru.railway.dto.TripRequest;
import com.duru.railway.dto.TripResponse;

public interface TripService {

    List<TripResponse> getAll();

    TripResponse getById(Long id);

    TripResponse create(TripRequest request);

    TripResponse update(Long id, TripRequest request);

    void delete(Long id);

    List<TripResponse> search(Long departureStationId, Long arrivalStationId, LocalDate date);
}
