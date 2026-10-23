package com.cycrilabs.vuestra.persons.api.organizations.entity;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

/**
 * Replaces job title, role and dates of an employment.
 */
@Getter
@Setter
public class UpdateEmploymentDTO {
    private String jobTitle;
    @NotNull
    private OrganizationRole role;
    private LocalDate startDate;
    private LocalDate endDate;
}
