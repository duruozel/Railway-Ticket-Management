package com.duru.railway.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PaymentRequest(
        @NotBlank String cardHolderName,
        @Pattern(regexp = "\\d{16}") String cardNumber,
        @Pattern(regexp = "\\d{2}/\\d{2}") String expiryDate,
        @Pattern(regexp = "\\d{3}") String cvv) {
}
