package com.duru.railway.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record TrainRequest(
        @NotBlank String name,
        @NotBlank String number,
        @Min(1) int seatCount) {
}
