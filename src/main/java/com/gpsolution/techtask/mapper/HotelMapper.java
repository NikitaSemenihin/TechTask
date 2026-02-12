package com.gpsolution.techtask.mapper;

import com.gpsolution.techtask.model.dto.AddressDto;
import com.gpsolution.techtask.model.dto.ArrivalTimeDto;
import com.gpsolution.techtask.model.dto.ContactsDto;
import com.gpsolution.techtask.model.dto.HotelDetailsDto;
import com.gpsolution.techtask.model.dto.HotelSummaryDto;
import com.gpsolution.techtask.model.entity.Address;
import com.gpsolution.techtask.model.entity.ArrivalTime;
import com.gpsolution.techtask.model.entity.Contacts;
import com.gpsolution.techtask.model.entity.Hotel;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;

@Component
public final class HotelMapper {
    public HotelMapper() {
    }

    public HotelSummaryDto toSummary(Hotel hotel) {
        return new HotelSummaryDto(
                hotel.getId(),
                hotel.getName(),
                hotel.getDescription(),
                toAddressLine(hotel.getAddress()),
                hotel.getContacts() == null ? null : hotel.getContacts().getPhone()
        );
    }

    public static HotelDetailsDto toDetails(Hotel hotel) {
        return new HotelDetailsDto(
                hotel.getId(),
                hotel.getName(),
                hotel.getDescription(),
                hotel.getBrand(),
                toAddressDto(hotel.getAddress()),
                toContactsDto(hotel.getContacts()),
                toArrivalTimeDto(hotel.getArrivalTime()),
                hotel.getAmenities() == null ? new LinkedHashSet<>() : new LinkedHashSet<>(hotel.getAmenities())
        );
    }

    public static AddressDto toAddressDto(Address address) {
        if (address == null) {
            return null;
        }
        return new AddressDto(
                address.getHouseNumber(),
                address.getStreet(),
                address.getCity(),
                address.getCountry(),
                address.getPostCode()
        );
    }

    public static ContactsDto toContactsDto(Contacts contacts) {
        if (contacts == null) {
            return null;
        }
        return new ContactsDto(contacts.getPhone(), contacts.getEmail());
    }

    public static ArrivalTimeDto toArrivalTimeDto(ArrivalTime arrivalTime) {
        if (arrivalTime == null) {
            return null;
        }
        return new ArrivalTimeDto(arrivalTime.getCheckIn(), arrivalTime.getCheckOut());
    }

    public static Address toAddress(AddressDto dto) {
        if (dto == null) {
            return null;
        }
        return new Address(dto.houseNumber(), dto.street(), dto.city(), dto.country(), dto.postCode());
    }

    public static Contacts toContacts(ContactsDto dto) {
        if (dto == null) {
            return null;
        }
        return new Contacts(dto.phone(), dto.email());
    }

    public static ArrivalTime toArrivalTime(ArrivalTimeDto dto) {
        if (dto == null) {
            return null;
        }
        return new ArrivalTime(dto.checkIn(), dto.checkOut());
    }

    public static String toAddressLine(Address address) {
        if (address == null) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        if (address.getHouseNumber() != null && !address.getHouseNumber().isBlank()) {
            builder.append(address.getHouseNumber()).append(" ");
        }
        if (address.getStreet() != null && !address.getStreet().isBlank()) {
            builder.append(address.getStreet());
        }
        if (address.getCity() != null && !address.getCity().isBlank()) {
            appendPart(builder, address.getCity());
        }
        if (address.getPostCode() != null && !address.getPostCode().isBlank()) {
            appendPart(builder, address.getPostCode());
        }
        if (address.getCountry() != null && !address.getCountry().isBlank()) {
            appendPart(builder, address.getCountry());
        }
        return builder.toString();
    }

    private static void appendPart(StringBuilder builder, String value) {
        if (!builder.isEmpty()) {
            builder.append(", ");
        }
        builder.append(value);
    }
}
