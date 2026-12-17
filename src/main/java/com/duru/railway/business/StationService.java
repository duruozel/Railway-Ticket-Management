package com.duru.railway.business;

import java.util.List;

import com.duru.railway.dto.StationRequest;
import com.duru.railway.dto.StationResponse;

public interface StationService {

    List<StationResponse> getAll();

    StationResponse create(StationRequest request);

    StationResponse update(Long id, StationRequest request);

    void delete(Long id);
}
