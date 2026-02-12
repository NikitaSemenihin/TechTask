package com.gpsolution.techtask.service;

import com.gpsolution.techtask.model.dto.HotelCreateRequest;
import com.gpsolution.techtask.model.dto.HotelDetailsDto;
import com.gpsolution.techtask.model.dto.HotelSummaryDto;

import java.util.List;
import java.util.Map;

public interface HotelService {
    List<HotelSummaryDto> getAllHotels();

    HotelDetailsDto getHotel(Long id);

    List<HotelSummaryDto> searchHotels(
            String name,
            String brand,
            String city,
            String country,
            List<String> amenities
    );

    HotelSummaryDto createHotel(HotelCreateRequest request);

    List<String> addAmenities(Long id, List<String> amenities);

    Map<String, Long> getHistogram(String param);
}
