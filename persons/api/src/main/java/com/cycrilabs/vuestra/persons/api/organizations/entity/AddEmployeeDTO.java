package com.cycrilabs.vuestra.persons.api.organizations.entity;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.Email;

import lombok.Getter;
import lombok.Setter;

/**
 * Employs an existing person, given by {@link #personId}, or a person given by name and email.
 * A person with the given email is reused; otherwise a natural person is created, which is
 * connected to a login with that email on its first login.
 */
@Getter
@Setter
public class AddEmployeeDTO {
    private UUID personId;
    /**
     * Required unless {@link #personId} is given.
     */
    private String firstName;
    private String lastName;
    @Email
    private String email;
    private String jobTitle;
    /**
     * Role of the employee; {@code null} means {@link OrganizationRole#EMPLOYEE}.
     */
    private OrganizationRole role;
    private LocalDate startDate;
    private LocalDate endDate;
}
