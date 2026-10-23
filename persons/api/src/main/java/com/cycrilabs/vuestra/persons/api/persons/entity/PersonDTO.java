package com.cycrilabs.vuestra.persons.api.persons.entity;

import java.time.LocalDateTime;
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
    private PersonStatus status;
    private String firstName;
    private String lastName;
    /**
     * Email of the person; may be {@code null}, e.g. for employees without a login.
     */
    private String email;
    private AddressDTO address;
    private SettingsDTO settings;
    /**
     * Time the person first logged in; {@code null} if the person never logged in.
     */
    private LocalDateTime loginConnectedAt;
}
