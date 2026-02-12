package com.gpsolution.techtask.controller;

import com.gpsolution.techtask.model.dto.HotelCreateRequest;
import com.gpsolution.techtask.model.dto.HotelDetailsDto;
import com.gpsolution.techtask.model.dto.HotelSummaryDto;
import com.gpsolution.techtask.service.HotelService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/property-view")
public class Controller {
    private final HotelService service;

    public Controller(HotelService service) {
        this.service = service;
    }

    @GetMapping("/hotels")
    public List<HotelSummaryDto> getHotels() {
        return service.getAllHotels();
    }

    @GetMapping("/hotels/{id}")
    public HotelDetailsDto getHotel(@PathVariable Long id) {
        return service.getHotel(id);
    }

    @GetMapping("/search")
    public List<HotelSummaryDto> searchHotels(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) List<String> amenities
    ) {
        return service.searchHotels(name, brand, city, country, amenities);
    }

    @PostMapping("/hotels")
    @ResponseStatus(HttpStatus.CREATED)
    public HotelSummaryDto createHotel(@Valid @RequestBody HotelCreateRequest request) {
        return service.createHotel(request);
    }

    @PostMapping("/hotels/{id}/amenities")
    public List<String> addAmenities(
            @PathVariable Long id,
            @Valid @RequestBody @NotEmpty List<@NotBlank String> amenities
    ) {
        return service.addAmenities(id, amenities);
    }

    @GetMapping("/histogram/{param}")
    public Map<String, Long> getHistogram(@PathVariable String param) {
        return service.getHistogram(param);
    }
}
