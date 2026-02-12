package com.gpsolution.techtask.repository;

import com.gpsolution.techtask.model.entity.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface HotelRepository extends JpaRepository<Hotel, Long>, JpaSpecificationExecutor<Hotel> {
    @Query("select h.brand as key, count(h) as value from Hotel h group by h.brand")
    List<Object[]> countByBrand();

    @Query("select h.address.city as key, count(h) as value from Hotel h group by h.address.city")
    List<Object[]> countByCity();

    @Query("select h.address.country as key, count(h) as value from Hotel h group by h.address.country")
    List<Object[]> countByCountry();

    @Query("select a as key, count(h) as value from Hotel h join h.amenities a group by a")
    List<Object[]> countByAmenity();

}
