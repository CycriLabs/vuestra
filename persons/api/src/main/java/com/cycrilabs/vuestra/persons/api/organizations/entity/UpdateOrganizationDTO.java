package com.cycrilabs.vuestra.persons.api.organizations.entity;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.persons.api.persons.entity.AddressDTO;

/**
 * Replaces name, email and address of an organization; {@code null} removes email or address.
 */
@Getter
@Setter
public class UpdateOrganizationDTO {
    @NotBlank
    private String name;
    @Email
    private String email;
    @Valid
    private AddressDTO address;
}
