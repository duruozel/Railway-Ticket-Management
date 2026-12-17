package com.duru.railway.presentation.api;

import java.security.Principal;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.duru.railway.business.SeatService;
import com.duru.railway.dto.SeatLockResponse;

@RestController
@RequestMapping("/api/seats")
public class SeatController {

    private final SeatService seatService;

    public SeatController(SeatService seatService) {
        this.seatService = seatService;
    }

    @PostMapping("/{id}/lock")
    public SeatLockResponse lock(@PathVariable Long id, Principal principal) {
        return seatService.lockSeat(id, principal.getName());
    }
}
