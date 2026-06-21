package com.cycrilabs.vuestra.persons.api.persons.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
public class PersonDTO extends BaseDTO {
    /**
     * Internal unique identifier of the account. Can be used to reference the account in the
     * system.
     */
    private UUID id;
    private PersonType personType;
    private String firstName;
    private String lastName;
    private String email;
    private AddressDTO address;
    private SettingsDTO settings;
}
