package com.gpsolution.techtask;

import com.gpsolution.techtask.exception.NotFoundException;
import com.gpsolution.techtask.mapper.HotelMapper;
import com.gpsolution.techtask.model.dto.AddressDto;
import com.gpsolution.techtask.model.dto.ArrivalTimeDto;
import com.gpsolution.techtask.model.dto.ContactsDto;
import com.gpsolution.techtask.model.dto.HotelCreateRequest;
import com.gpsolution.techtask.model.dto.HotelDetailsDto;
import com.gpsolution.techtask.model.dto.HotelSummaryDto;
import com.gpsolution.techtask.model.entity.Address;
import com.gpsolution.techtask.model.entity.ArrivalTime;
import com.gpsolution.techtask.model.entity.Contacts;
import com.gpsolution.techtask.model.entity.Hotel;
import com.gpsolution.techtask.repository.HotelRepository;
import com.gpsolution.techtask.service.impl.ServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceTest {

    @Mock
    private HotelRepository hotelRepository;

    @Mock
    private HotelMapper hotelMapper;

    @InjectMocks
    private ServiceImpl service;

    @Test
    void getAllHotels_shouldReturnMappedList_whenRepositoryReturnsHotels() {
        Hotel first = hotel(1L, "Sunrise");
        Hotel second = hotel(2L, "Harbor");
        HotelSummaryDto firstSummary = new HotelSummaryDto(1L, "Sunrise", "Description",
                "1 Main, City, 10000, US", "+1");
        HotelSummaryDto secondSummary = new HotelSummaryDto(2L, "Harbor", "Description",
                "1 Main, City, 10000, US", "+1");

        when(hotelRepository.findAll()).thenReturn(List.of(first, second));
        when(hotelMapper.toSummary(first)).thenReturn(firstSummary);
        when(hotelMapper.toSummary(second)).thenReturn(secondSummary);

        List<HotelSummaryDto> result = service.getAllHotels();

        assertEquals(List.of(firstSummary, secondSummary), result);
        verify(hotelRepository).findAll();
        verify(hotelMapper).toSummary(first);
        verify(hotelMapper).toSummary(second);
    }

    @Test
    void getAllHotels_shouldReturnEmptyList_whenRepositoryReturnsEmptyList() {
        when(hotelRepository.findAll()).thenReturn(List.of());

        List<HotelSummaryDto> result = service.getAllHotels();

        assertTrue(result.isEmpty());
        verify(hotelRepository).findAll();
        verify(hotelMapper, never()).toSummary(any());
    }

    @Test
    void getHotel_shouldReturnDetails_whenHotelExists() {
        Hotel hotel = hotel(10L, "Harbor View");
        hotel.setBrand("BrandX");
        hotel.setAmenities(new LinkedHashSet<>(List.of("WiFi", "Pool")));
        when(hotelRepository.findById(10L)).thenReturn(Optional.of(hotel));

        HotelDetailsDto result = service.getHotel(10L);

        assertEquals(10L, result.id());
        assertEquals("Harbor View", result.name());
        assertEquals("BrandX", result.brand());
        assertEquals("City", result.address().city());
        assertEquals("+1", result.contacts().phone());
        assertEquals("14:00", result.arrivalTime().checkIn());
        assertEquals(new LinkedHashSet<>(List.of("WiFi", "Pool")), result.amenities());
        verify(hotelRepository).findById(10L);
    }

    @Test
    void getHotel_shouldThrowNotFoundException_whenHotelDoesNotExist() {
        when(hotelRepository.findById(777L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> service.getHotel(777L));

        assertEquals("Hotel not found: 777", ex.getMessage());
        verify(hotelRepository).findById(777L);
    }

    @Test
    void searchHotels_shouldPassSpecificationToRepository_andMapResult() {
        Hotel hotel = hotel(3L, "Blue Sky");
        HotelSummaryDto summary = new HotelSummaryDto(3L, "Blue Sky", "Description",
                "1 Main, City, 10000, US", "+1");

        when(hotelRepository.findAll(any(Specification.class))).thenReturn(List.of(hotel));
        when(hotelMapper.toSummary(hotel)).thenReturn(summary);

        List<HotelSummaryDto> result = service.searchHotels(
                "blue",
                "brand",
                "city",
                "country",
                List.of("Pool", "WiFi")
        );

        assertEquals(List.of(summary), result);

        ArgumentCaptor<Specification<Hotel>> specCaptor = ArgumentCaptor.forClass(Specification.class);
        verify(hotelRepository).findAll(specCaptor.capture());
        assertNotNull(specCaptor.getValue());
        verify(hotelMapper).toSummary(hotel);
    }

    @Test
    void searchHotels_shouldThrowIllegalArgumentException_whenAmenitiesContainOnlyBlankValues() {
        when(hotelRepository.findAll(any(Specification.class))).thenAnswer(invocation -> {
            Specification<Hotel> spec = invocation.getArgument(0);
            spec.toPredicate(
                    org.mockito.Mockito.mock(jakarta.persistence.criteria.Root.class),
                    org.mockito.Mockito.mock(jakarta.persistence.criteria.CriteriaQuery.class),
                    org.mockito.Mockito.mock(jakarta.persistence.criteria.CriteriaBuilder.class)
            );
            return List.of();
        });

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.searchHotels(null, null, null, null, List.of(" ", "   ")));

        assertEquals("Amenities must contain at least one non-blank value", ex.getMessage());
    }

    @Test
    void searchHotels_shouldThrowIllegalArgumentException_whenAmenitiesContainOnlyNullsAndBlankValues() {
        when(hotelRepository.findAll(any(Specification.class))).thenAnswer(invocation -> {
            Specification<Hotel> spec = invocation.getArgument(0);
            spec.toPredicate(
                    org.mockito.Mockito.mock(jakarta.persistence.criteria.Root.class),
                    org.mockito.Mockito.mock(jakarta.persistence.criteria.CriteriaQuery.class),
                    org.mockito.Mockito.mock(jakarta.persistence.criteria.CriteriaBuilder.class)
            );
            return List.of();
        });

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.searchHotels(null, null, null, null, Arrays.asList(null, " ")));

        assertEquals("Amenities must contain at least one non-blank value", ex.getMessage());
    }

    @Test
    void searchHotels_shouldReturnEmptyList_whenRepositoryReturnsEmptyList() {
        when(hotelRepository.findAll(any(Specification.class))).thenReturn(List.of());

        List<HotelSummaryDto> result = service.searchHotels("name", "brand", "city", "country", null);

        assertTrue(result.isEmpty());
        verify(hotelRepository).findAll(any(Specification.class));
        verify(hotelMapper, never()).toSummary(any());
    }

    @Test
    void createHotel_shouldMapRequestToEntitySaveAndReturnSummary() {
        HotelCreateRequest request = new HotelCreateRequest(
                "Nova",
                "Center hotel",
                "BrandY",
                new AddressDto("7", "Baker St", "London", "UK", "NW1"),
                new ContactsDto("+44-123", "hello@nova.com"),
                new ArrivalTimeDto("13:00", "11:00")
        );

        HotelSummaryDto summary = new HotelSummaryDto(99L, "Nova", "Center hotel",
                "7 Baker St, London, NW1, UK", "+44-123");
        when(hotelRepository.save(any(Hotel.class))).thenAnswer(invocation -> {
            Hotel value = invocation.getArgument(0);
            value.setId(99L);
            return value;
        });
        when(hotelMapper.toSummary(any(Hotel.class))).thenReturn(summary);

        HotelSummaryDto result = service.createHotel(request);

        assertEquals(summary, result);

        ArgumentCaptor<Hotel> hotelCaptor = ArgumentCaptor.forClass(Hotel.class);
        verify(hotelRepository).save(hotelCaptor.capture());
        Hotel saved = hotelCaptor.getValue();
        assertEquals("Nova", saved.getName());
        assertEquals("Center hotel", saved.getDescription());
        assertEquals("BrandY", saved.getBrand());
        assertEquals("London", saved.getAddress().getCity());
        assertEquals("+44-123", saved.getContacts().getPhone());
        assertEquals("13:00", saved.getArrivalTime().getCheckIn());
        verify(hotelMapper).toSummary(any(Hotel.class));
    }

    @Test
    void addAmenities_shouldAddOnlyNonBlankUniqueAmenities_whenHotelExists() {
        Hotel hotel = hotel(5L, "Amenity Inn");
        hotel.setAmenities(new LinkedHashSet<>(List.of("WiFi")));
        when(hotelRepository.findById(5L)).thenReturn(Optional.of(hotel));
        when(hotelRepository.save(hotel)).thenReturn(hotel);

        List<String> result = service.addAmenities(5L, List.of("Pool", " ", "WiFi", "Spa"));

        assertEquals(List.of("WiFi", "Pool", "Spa"), result);
        assertEquals(new LinkedHashSet<>(List.of("WiFi", "Pool", "Spa")), hotel.getAmenities());
        verify(hotelRepository).findById(5L);
        verify(hotelRepository).save(hotel);
    }

    @Test
    void addAmenities_shouldInitializeAmenitiesSet_whenCurrentAmenitiesIsNull() {
        Hotel hotel = hotel(6L, "Null Set Hotel");
        hotel.setAmenities(null);
        when(hotelRepository.findById(6L)).thenReturn(Optional.of(hotel));
        when(hotelRepository.save(hotel)).thenReturn(hotel);

        List<String> result = service.addAmenities(6L, List.of("Gym"));

        assertEquals(List.of("Gym"), result);
        assertEquals(new LinkedHashSet<>(List.of("Gym")), hotel.getAmenities());
        verify(hotelRepository).findById(6L);
        verify(hotelRepository).save(hotel);
    }

    @Test
    void addAmenities_shouldThrowIllegalArgumentException_whenAmenitiesAreNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.addAmenities(5L, null));

        assertEquals("Amenities must not be null or empty", ex.getMessage());
        verify(hotelRepository, never()).findById(any());
        verify(hotelRepository, never()).save(any());
    }

    @Test
    void addAmenities_shouldThrowIllegalArgumentException_whenAmenitiesAreEmpty() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.addAmenities(5L, List.of()));

        assertEquals("Amenities must not be null or empty", ex.getMessage());
        verify(hotelRepository, never()).findById(any());
        verify(hotelRepository, never()).save(any());
    }

    @Test
    void addAmenities_shouldThrowNotFoundException_whenHotelDoesNotExist() {
        when(hotelRepository.findById(999L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
                () -> service.addAmenities(999L, List.of("Spa")));

        assertEquals("Hotel not found: 999", ex.getMessage());
        verify(hotelRepository).findById(999L);
        verify(hotelRepository, never()).save(any());
    }

    @Test
    void getHistogram_shouldReturnBrandHistogram_whenParamIsBrand() {
        when(hotelRepository.countByBrand()).thenReturn(List.<Object[]>of(
                new Object[]{"Hilton", 2L},
                new Object[]{"Sheraton", 1L}
        ));

        Map<String, Long> result = service.getHistogram("brand");

        assertEquals(Map.of("Hilton", 2L, "Sheraton", 1L), result);
        verify(hotelRepository).countByBrand();
    }

    @Test
    void getHistogram_shouldReturnCityHistogram_whenParamIsCity() {
        when(hotelRepository.countByCity()).thenReturn(List.<Object[]>of(new Object[]{"New York", 3L}));

        Map<String, Long> result = service.getHistogram("city");

        assertEquals(Map.of("New York", 3L), result);
        verify(hotelRepository).countByCity();
    }

    @Test
    void getHistogram_shouldReturnCountryHistogram_whenParamIsCountry() {
        when(hotelRepository.countByCountry()).thenReturn(List.<Object[]>of(new Object[]{"USA", 4L}));

        Map<String, Long> result = service.getHistogram("country");

        assertEquals(Map.of("USA", 4L), result);
        verify(hotelRepository).countByCountry();
    }

    @Test
    void getHistogram_shouldReturnAmenitiesHistogram_whenParamIsAmenities() {
        when(hotelRepository.countByAmenity()).thenReturn(List.<Object[]>of(new Object[]{"WiFi", 10L}));

        Map<String, Long> result = service.getHistogram("amenities");

        assertEquals(Map.of("WiFi", 10L), result);
        verify(hotelRepository).countByAmenity();
    }

    @Test
    void getHistogram_shouldBeCaseInsensitiveForParam() {
        when(hotelRepository.countByBrand()).thenReturn(List.<Object[]>of(new Object[]{"BrandX", 5L}));

        Map<String, Long> result = service.getHistogram("BrAnD");

        assertEquals(Map.of("BrandX", 5L), result);
        verify(hotelRepository).countByBrand();
    }

    @Test
    void getHistogram_shouldFilterOutNullAndBlankKeys_andReplaceNullCountWithZero() {
        when(hotelRepository.countByBrand()).thenReturn(List.of(
                new Object[]{null, 9L},
                new Object[]{"", 8L},
                new Object[]{"   ", 7L},
                new Object[]{"Hilton", null},
                new Object[]{"Marriott", 3L}
        ));

        Map<String, Long> result = service.getHistogram("brand");

        assertEquals(Map.of("Hilton", 0L, "Marriott", 3L), result);
        verify(hotelRepository).countByBrand();
    }

    @Test
    void getHistogram_shouldThrowIllegalArgumentException_whenParamUnsupported() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.getHistogram("stars"));

        assertEquals("Unsupported histogram param: stars", ex.getMessage());
    }

    @Test
    void getHistogram_shouldThrowNullPointerException_whenParamIsNull() {
        assertThrows(NullPointerException.class, () -> service.getHistogram(null));
    }

    private Hotel hotel(Long id, String name) {
        Hotel hotel = new Hotel();
        hotel.setId(id);
        hotel.setName(name);
        hotel.setDescription("Description");
        hotel.setBrand("Brand");
        hotel.setAddress(new Address("1", "Main", "City", "US", "10000"));
        hotel.setContacts(new Contacts("+1", "mail@test.com"));
        hotel.setArrivalTime(new ArrivalTime("14:00", "12:00"));
        hotel.setAmenities(new LinkedHashSet<>());
        return hotel;
    }
}
