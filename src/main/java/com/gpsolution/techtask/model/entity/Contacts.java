package com.gpsolution.techtask.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Contacts {
    @Column(name = "contacts_phone")
    private String phone;

    @Column(name = "contacts_email")
    @Email
    private String email;
}
