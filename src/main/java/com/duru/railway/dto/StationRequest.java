package com.duru.railway.dto;

import jakarta.validation.constraints.NotBlank;

public record StationRequest(
        @NotBlank String name,
        @NotBlank String city) {
}
