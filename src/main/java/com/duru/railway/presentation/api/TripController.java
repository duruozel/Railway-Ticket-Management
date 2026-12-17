package com.duru.railway.presentation.api;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.duru.railway.business.SeatService;
import com.duru.railway.business.StationService;
import com.duru.railway.business.TripService;
import com.duru.railway.dto.SeatResponse;
import com.duru.railway.dto.StationResponse;
import com.duru.railway.dto.TripResponse;

// Yolcuların kullandığı, giriş yapmış herkese açık sefer adresleri
@RestController
@RequestMapping("/api")
public class TripController {

    private final TripService tripService;
    private final SeatService seatService;
    private final StationService stationService;

    public TripController(TripService tripService, SeatService seatService, StationService stationService) {
        this.tripService = tripService;
        this.seatService = seatService;
        this.stationService = stationService;
    }

    // Arama formundaki istasyon listesi için
    @GetMapping("/stations")
    public List<StationResponse> getStations() {
        return stationService.getAll();
    }

    // Örnek: /api/trips/search?from=1&to=2&date=2026-12-20
    @GetMapping("/trips/search")
    public List<TripResponse> search(@RequestParam Long from, @RequestParam Long to, @RequestParam LocalDate date) {
        return tripService.search(from, to, date);
    }

    @GetMapping("/trips/{id}")
    public TripResponse getTrip(@PathVariable Long id) {
        return tripService.getById(id);
    }

    @GetMapping("/trips/{id}/seats")
    public List<SeatResponse> getSeats(@PathVariable Long id, Principal principal) {
        return seatService.getSeats(id, principal.getName());
    }
}
