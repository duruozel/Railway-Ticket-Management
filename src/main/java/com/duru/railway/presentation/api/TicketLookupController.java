package com.duru.railway.presentation.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.duru.railway.business.ReservationService;
import com.duru.railway.dto.TicketLookupResponse;

// Giriş gerektirmeyen PNR sorgulama (SecurityConfig'te permitAll)
@RestController
@RequestMapping("/api/tickets")
public class TicketLookupController {

    private final ReservationService reservationService;

    public TicketLookupController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    // Örnek: GET /api/tickets/lookup?pnr=AB12CD&lastName=Yılmaz
    @GetMapping("/lookup")
    public TicketLookupResponse lookup(@RequestParam String pnr, @RequestParam String lastName) {
        return reservationService.lookupByPnr(pnr, lastName);
    }
}
