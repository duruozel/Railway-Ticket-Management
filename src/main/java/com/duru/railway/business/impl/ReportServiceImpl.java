package com.duru.railway.business.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.duru.railway.business.ReportService;
import com.duru.railway.dataaccess.TripSummaryRepository;
import com.duru.railway.dto.TripSummaryResponse;
import com.duru.railway.model.TripSummary;

@Service
public class ReportServiceImpl implements ReportService {

    private static final int MAX_LIMIT = 500;

    private final TripSummaryRepository tripSummaryRepository;

    public ReportServiceImpl(TripSummaryRepository tripSummaryRepository) {
        this.tripSummaryRepository = tripSummaryRepository;
    }

    @Override
    public List<TripSummaryResponse> getTripSummaries(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, MAX_LIMIT));

        List<TripSummaryResponse> result = new ArrayList<>();
        for (TripSummary summary : tripSummaryRepository.findTopByRevenue(safeLimit)) {
            result.add(TripSummaryResponse.from(summary));
        }
        return result;
    }
}
