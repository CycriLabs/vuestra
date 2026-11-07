package com.cycrilabs.vuestra.persons.api.organizations.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

/**
 * Name and description of a team to create or update.
 */
@Getter
@Setter
public class SaveTeamDTO {
    @NotBlank
    @Size(max = 100)
    private String name;
    @Size(max = 255)
    private String description;
}
