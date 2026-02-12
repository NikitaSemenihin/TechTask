package com.gpsolution.techtask.service.impl;

import com.gpsolution.techtask.exception.NotFoundException;
import com.gpsolution.techtask.mapper.HotelMapper;
import com.gpsolution.techtask.model.dto.HotelCreateRequest;
import com.gpsolution.techtask.model.dto.HotelDetailsDto;
import com.gpsolution.techtask.model.dto.HotelSummaryDto;
import com.gpsolution.techtask.model.entity.Hotel;
import com.gpsolution.techtask.repository.HotelRepository;
import com.gpsolution.techtask.service.HotelService;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
@Transactional
public class ServiceImpl implements HotelService {
    private final HotelRepository hotelRepository;
    private final HotelMapper hotelMapper;

    public ServiceImpl(HotelRepository hotelRepository, HotelMapper hotelMapper) {
        this.hotelRepository = hotelRepository;
        this.hotelMapper = hotelMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<HotelSummaryDto> getAllHotels() {
        return hotelRepository.findAll().stream()
                .map(hotelMapper::toSummary)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public HotelDetailsDto getHotel(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Hotel not found: " + id));
        return HotelMapper.toDetails(hotel);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HotelSummaryDto> searchHotels(String name, String brand, String city, String country,
                                              List<String> amenities) {
        Specification<Hotel> spec = buildSpecification(name, brand, city, country, amenities);
        return hotelRepository.findAll(spec).stream()
                .map(hotelMapper::toSummary)
                .toList();
    }

    @Override
    public HotelSummaryDto createHotel(HotelCreateRequest request) {
        Hotel hotel = new Hotel();
        hotel.setName(request.name());
        hotel.setDescription(request.description());
        hotel.setBrand(request.brand());
        hotel.setAddress(HotelMapper.toAddress(request.address()));
        hotel.setContacts(HotelMapper.toContacts(request.contacts()));
        hotel.setArrivalTime(HotelMapper.toArrivalTime(request.arrivalTime()));
        Hotel saved = hotelRepository.save(hotel);
        return hotelMapper.toSummary(saved);
    }

    @Override
    public List<String> addAmenities(Long id, List<String> amenities) {
        if (amenities == null || amenities.isEmpty()) {
            throw new IllegalArgumentException("Amenities must not be null or empty");
        }
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Hotel not found: " + id));
        Set<String> existing = hotel.getAmenities();
        if (existing == null) {
            existing = new LinkedHashSet<>();
            hotel.setAmenities(existing);
        }
        for (String amenity : amenities) {
            if (amenity != null && !amenity.isBlank()) {
                existing.add(amenity);
            }
        }
        hotelRepository.save(hotel);
        return existing.stream().toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getHistogram(String param) {
        return switch (param.toLowerCase(Locale.ROOT)) {
            case "brand" -> toHistogram(hotelRepository.countByBrand());
            case "city" -> toHistogram(hotelRepository.countByCity());
            case "country" -> toHistogram(hotelRepository.countByCountry());
            case "amenities" -> toHistogram(hotelRepository.countByAmenity());
            default -> throw new IllegalArgumentException("Unsupported histogram param: " + param);
        };
    }

    private Map<String, Long> toHistogram(List<Object[]> rows) {
        Map<String, Long> result = new LinkedHashMap<>();
        for (Object[] row : rows) {
            String key = row[0] == null ? null : row[0].toString();
            Long value = row[1] == null ? 0L : (Long) row[1];
            if (key != null && !key.isBlank()) {
                result.put(key, value);
            }
        }
        return result;
    }

    private Specification<Hotel> buildSpecification(
            String name,
            String brand,
            String city,
            String country,
            List<String> amenities
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new java.util.ArrayList<>();
            if (name != null && !name.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase(Locale.ROOT) + "%"));
            }
            if (brand != null && !brand.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("brand")), "%" + brand.toLowerCase(Locale.ROOT) + "%"));
            }
            if (city != null && !city.isBlank()) {
                predicates.add(cb.equal(
                        cb.lower(root.get("address").get("city")),
                        city.trim().toLowerCase(Locale.ROOT)
                ));
            }
            if (country != null && !country.isBlank()) {
                predicates.add(cb.equal(
                        cb.lower(root.get("address").get("country")),
                        country.trim().toLowerCase(Locale.ROOT)
                ));
            }
            if (amenities != null) {
                List<String> normalized = amenities.stream()
                        .filter(value -> value != null && !value.isBlank())
                        .map(value -> value.toLowerCase(Locale.ROOT))
                        .distinct()
                        .toList();

                if (normalized.isEmpty()) {
                    throw new IllegalArgumentException("Amenities must contain at least one non-blank value");
                }

                query.distinct(true);
                Join<Object, Object> join = root.join("amenities", JoinType.LEFT);
                predicates.add(cb.lower(join.as(String.class)).in(normalized));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
