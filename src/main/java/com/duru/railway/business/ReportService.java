package com.duru.railway.business;

import java.util.List;

import com.duru.railway.dto.TripSummaryResponse;

public interface ReportService {

    List<TripSummaryResponse> getTripSummaries(int limit);
}
