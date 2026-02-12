package com.gpsolution.techtask.model.dto;

import jakarta.validation.constraints.NotBlank;

public record ArrivalTimeDto(
        @NotBlank
        String checkIn,
        String checkOut
) {
}
