package com.cycrilabs.vuestra.persons.api.organizations.entity;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

/**
 * Employments to add to a team.
 */
@Getter
@Setter
public class AddTeamMembersDTO {
    @NotEmpty
    private List<@NotNull UUID> employmentIds;
}
