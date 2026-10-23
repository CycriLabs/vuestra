package com.cycrilabs.vuestra.persons.api.persons.entity;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

/**
 * Data of a login, taken from its token, to resolve or create the person of the login.
 */
@Getter
@Setter
public class ConnectLoginDTO {
    @NotBlank
    @Email
    private String email;
    @NotBlank
    private String firstName;
    private String lastName;
}
