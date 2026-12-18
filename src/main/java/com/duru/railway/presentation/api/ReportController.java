package com.duru.railway.presentation.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.duru.railway.business.ReportService;
import com.duru.railway.dto.TripSummaryResponse;

// trip_summary_view'dan gelen özet rapor. Sadece ADMIN.
@RestController
@RequestMapping("/api/admin/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    // Örnek: GET /api/admin/reports/trip-summary?limit=10
    @GetMapping("/trip-summary")
    public List<TripSummaryResponse> getTripSummary(@RequestParam(defaultValue = "20") int limit) {
        return reportService.getTripSummaries(limit);
    }
}
