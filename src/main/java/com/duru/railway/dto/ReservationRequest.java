package com.duru.railway.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record ReservationRequest(
        @NotNull Long seatId,
        @NotBlank String passengerFirstName,
        @NotBlank String passengerLastName,
        @Pattern(regexp = "\\d{11}") String passengerIdentityNumber) {
}
