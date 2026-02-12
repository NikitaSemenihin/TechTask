package com.gpsolution.techtask;

import com.gpsolution.techtask.repository.HotelRepository;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class ControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private HotelRepository hotelRepository;

    @AfterEach
    void tearDown() {
        hotelRepository.deleteAll();
    }

    @Test
    void createHotelThenGetHotel_shouldReturnCreatedEntity() throws Exception {
        String uniqueName = "IT-Hotel-" + UUID.randomUUID();

        String createResponse = mockMvc.perform(post("/property-view/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validHotelPayload(uniqueName, "IntegrationBrand", "Boston", "integration@test.com")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value(uniqueName))
                .andExpect(jsonPath("$.brand").doesNotExist())
                .andReturn()
                .getResponse()
                .getContentAsString();

        long createdId = extractId(createResponse);

        mockMvc.perform(get("/property-view/hotels/{id}", createdId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdId))
                .andExpect(jsonPath("$.name").value(uniqueName))
                .andExpect(jsonPath("$.brand").value("IntegrationBrand"))
                .andExpect(jsonPath("$.address.city").value("Boston"))
                .andExpect(jsonPath("$.contacts.phone").value("+1-555-0100"))
                .andExpect(jsonPath("$.arrivalTime.checkIn").value("14:00"));
    }

    @Test
    void createHotel_shouldReturn400_whenRequestInvalid() throws Exception {
        String payloadMissingBrand = """
                {
                  "name": "NoBrand",
                  "description": "Invalid payload",
                  "address": {
                    "houseNumber": "10",
                    "street": "Main Street",
                    "city": "Boston",
                    "country": "US",
                    "postCode": "02108"
                  },
                  "contacts": {
                    "phone": "+1-555-0100",
                    "email": "integration@test.com"
                  },
                  "arrivalTime": {
                    "checkIn": "14:00",
                    "checkOut": "12:00"
                  }
                }
                """;

        mockMvc.perform(post("/property-view/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadMissingBrand))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/property-view/hotels"));
    }

    @Test
    void createHotel_shouldReturn409_whenHotelNameAlreadyExists() throws Exception {
        String duplicatedName = "IT-Duplicate-" + UUID.randomUUID();

        mockMvc.perform(post("/property-view/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validHotelPayload(duplicatedName, "Brand-A", "New York", "first@test.com")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/property-view/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validHotelPayload(duplicatedName, "Brand-B", "Chicago", "second@test.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Data integrity violation"))
                .andExpect(jsonPath("$.path").value("/property-view/hotels"));
    }

    @Test
    void addAmenities_shouldMergeUniqueAmenities() throws Exception {
        long createdId = createHotelAndExtractId("IT-Amenities-" + UUID.randomUUID());

        mockMvc.perform(post("/property-view/hotels/{id}/amenities", createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[\"WiFi\",\"Spa\",\"WiFi\"]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", Matchers.containsInAnyOrder("WiFi", "Spa")));

        mockMvc.perform(get("/property-view/hotels/{id}", createdId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amenities", Matchers.containsInAnyOrder("WiFi", "Spa")));
    }

    @Test
    void addAmenities_shouldReturn400_whenRequestBodyIsEmptyArray() throws Exception {
        long createdId = createHotelAndExtractId("IT-EmptyAmenities-" + UUID.randomUUID());

        mockMvc.perform(post("/property-view/hotels/{id}/amenities", createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[]"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/property-view/hotels/" + createdId + "/amenities"));
    }

    @Test
    void addAmenities_shouldReturn400_whenRequestBodyContainsBlankAmenity() throws Exception {
        long createdId = createHotelAndExtractId("IT-BlankAmenity-" + UUID.randomUUID());

        mockMvc.perform(post("/property-view/hotels/{id}/amenities", createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[\"WiFi\",\" \" ]"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/property-view/hotels/" + createdId + "/amenities"));
    }

    @Test
    void searchHotels_shouldReturn400_whenAmenitiesQueryContainsOnlyBlankValues() throws Exception {
        mockMvc.perform(get("/property-view/search")
                        .param("amenities", " ", "   "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Amenities must contain at least one non-blank value"))
                .andExpect(jsonPath("$.path").value("/property-view/search"));
    }

    @Test
    void getHotel_shouldReturn404_whenHotelNotFound() throws Exception {
        mockMvc.perform(get("/property-view/hotels/{id}", 999_999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Hotel not found: 999999"))
                .andExpect(jsonPath("$.path").value("/property-view/hotels/999999"));
    }

    private long createHotelAndExtractId(String name) throws Exception {
        String response = mockMvc.perform(post("/property-view/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validHotelPayload(name, "AmenitiesBrand", "Chicago", "amenities@test.com")))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return extractId(response);
    }

    private String validHotelPayload(String name, String brand, String city, String email) {
        return """
                {
                  "name": "%s",
                  "description": "Created from integration test",
                  "brand": "%s",
                  "address": {
                    "houseNumber": "10",
                    "street": "Main Street",
                    "city": "%s",
                    "country": "US",
                    "postCode": "02108"
                  },
                  "contacts": {
                    "phone": "+1-555-0100",
                    "email": "%s"
                  },
                  "arrivalTime": {
                    "checkIn": "14:00",
                    "checkOut": "12:00"
                  }
                }
                """.formatted(name, brand, city, email);
    }

    private long extractId(String json) {
        Pattern pattern = Pattern.compile("\\\"id\\\"\\s*:\\s*(\\d+)");
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            throw new IllegalStateException("Cannot extract id from response: " + json);
        }
        return Long.parseLong(matcher.group(1));
    }
}
