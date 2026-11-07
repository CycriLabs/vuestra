package com.cycrilabs.vuestra.persons.api.organizations.entity;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

/**
 * Employment of a person by an organization, with the data of the person.
 */
@Getter
@Setter
public class EmployeeDTO {
    private UUID employmentId;
    private UUID personId;
    private String firstName;
    private String lastName;
    private String email;
    private String jobTitle;
    private OrganizationRole role;
    private LocalDate startDate;
    private LocalDate endDate;
    private LoginStatus loginStatus;
    /**
     * Teams of the employee, ordered by name.
     */
    private List<TeamRefDTO> teams = List.of();
}
