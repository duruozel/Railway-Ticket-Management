package com.duru.railway.presentation.api;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.duru.railway.business.ReservationService;
import com.duru.railway.dto.PaymentRequest;
import com.duru.railway.dto.ReservationRequest;
import com.duru.railway.dto.ReservationResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse create(@Valid @RequestBody ReservationRequest request, Principal principal) {
        return reservationService.create(request, principal.getName());
    }

    @GetMapping("/{id}")
    public ReservationResponse get(@PathVariable Long id, Principal principal) {
        return reservationService.getMyReservation(id, principal.getName());
    }

    @PostMapping("/{id}/pay")
    public ReservationResponse pay(@PathVariable Long id, @Valid @RequestBody PaymentRequest request,
                                   Principal principal) {
        return reservationService.pay(id, request, principal.getName());
    }

    @GetMapping("/my")
    public List<ReservationResponse> myTickets(Principal principal) {
        return reservationService.getMyTickets(principal.getName());
    }

    @PostMapping("/{id}/cancel")
    public ReservationResponse cancel(@PathVariable Long id, Principal principal) {
        return reservationService.cancelMyTicket(id, principal.getName());
    }
}
