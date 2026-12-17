package com.duru.railway.business.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.duru.railway.business.TrainService;
import com.duru.railway.business.exception.AlreadyExistsException;
import com.duru.railway.business.exception.BusinessException;
import com.duru.railway.business.exception.NotFoundException;
import com.duru.railway.dataaccess.TrainRepository;
import com.duru.railway.dataaccess.TripRepository;
import com.duru.railway.dto.TrainRequest;
import com.duru.railway.dto.TrainResponse;
import com.duru.railway.model.Train;

@Service
public class TrainServiceImpl implements TrainService {

    private final TrainRepository trainRepository;
    private final TripRepository tripRepository;

    public TrainServiceImpl(TrainRepository trainRepository, TripRepository tripRepository) {
        this.trainRepository = trainRepository;
        this.tripRepository = tripRepository;
    }

    @Override
    public List<TrainResponse> getAll() {
        List<Train> trains = trainRepository.findAll();
        return trains.stream().map(TrainResponse::from).toList();
    }

    @Override
    public TrainResponse create(TrainRequest request) {
        String number = request.number().trim();

        if (trainRepository.existsByNumber(number)) {
            throw new AlreadyExistsException("Bu numarayla bir tren zaten var: " + number);
        }

        Train train = new Train(request.name().trim(), number, request.seatCount());
        return TrainResponse.from(trainRepository.save(train));
    }

    @Override
    public TrainResponse update(Long id, TrainRequest request) {
        Train train = findTrain(id);
        String number = request.number().trim();

        if (trainRepository.existsByNumberAndIdNot(number, id)) {
            throw new AlreadyExistsException("Bu numarayla bir tren zaten var: " + number);
        }

        train.update(request.name().trim(), number, request.seatCount());
        return TrainResponse.from(trainRepository.save(train));
    }

    @Override
    public void delete(Long id) {
        Train train = findTrain(id);

        if (tripRepository.existsByTrain(train)) {
            throw new BusinessException("Bu trene ait seferler olduğu için silinemez.");
        }

        trainRepository.delete(train);
    }

    private Train findTrain(Long id) {
        Train train = trainRepository.findById(id).orElse(null);
        if (train == null) {
            throw new NotFoundException("Tren bulunamadı: " + id);
        }
        return train;
    }
}
