package com.gpsolution.techtask.model.dto;

public record HotelSummaryDto(
        Long id,
        String name,
        String description,
        String address,
        String phone
) {
}
