package com.duru.railway.business;

import java.util.List;

import com.duru.railway.dto.TrainRequest;
import com.duru.railway.dto.TrainResponse;

public interface TrainService {

    List<TrainResponse> getAll();

    TrainResponse create(TrainRequest request);

    TrainResponse update(Long id, TrainRequest request);

    void delete(Long id);
}
