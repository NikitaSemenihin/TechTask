package com.gpsolution.techtask.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ArrivalTime {
    @Column(name = "arrival_check_in")
    private String checkIn;

    @Column(name = "arrival_check_out")
    private String checkOut;
}
