package com.duru.railway.business.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.duru.railway.business.StationService;
import com.duru.railway.business.exception.AlreadyExistsException;
import com.duru.railway.business.exception.BusinessException;
import com.duru.railway.business.exception.NotFoundException;
import com.duru.railway.dataaccess.StationRepository;
import com.duru.railway.dataaccess.TripRepository;
import com.duru.railway.dto.StationRequest;
import com.duru.railway.dto.StationResponse;
import com.duru.railway.model.Station;

@Service
public class StationServiceImpl implements StationService {

    private final StationRepository stationRepository;
    private final TripRepository tripRepository;

    public StationServiceImpl(StationRepository stationRepository, TripRepository tripRepository) {
        this.stationRepository = stationRepository;
        this.tripRepository = tripRepository;
    }

    @Override
    public List<StationResponse> getAll() {
        List<Station> stations = stationRepository.findAll();
        return stations.stream().map(StationResponse::from).toList();
    }

    @Override
    public StationResponse create(StationRequest request) {
        String name = request.name().trim();

        if (stationRepository.existsByName(name)) {
            throw new AlreadyExistsException("Bu isimde bir istasyon zaten var: " + name);
        }

        Station station = new Station(name, request.city().trim());
        return StationResponse.from(stationRepository.save(station));
    }

    @Override
    public StationResponse update(Long id, StationRequest request) {
        Station station = findStation(id);
        String name = request.name().trim();

        if (stationRepository.existsByNameAndIdNot(name, id)) {
            throw new AlreadyExistsException("Bu isimde bir istasyon zaten var: " + name);
        }

        station.update(name, request.city().trim());
        return StationResponse.from(stationRepository.save(station));
    }

    @Override
    public void delete(Long id) {
        Station station = findStation(id);

        if (tripRepository.existsByDepartureStationOrArrivalStation(station, station)) {
            throw new BusinessException("Bu istasyonu kullanan seferler olduğu için silinemez.");
        }

        stationRepository.delete(station);
    }

    private Station findStation(Long id) {
        Station station = stationRepository.findById(id).orElse(null);
        if (station == null) {
            throw new NotFoundException("İstasyon bulunamadı: " + id);
        }
        return station;
    }
}
