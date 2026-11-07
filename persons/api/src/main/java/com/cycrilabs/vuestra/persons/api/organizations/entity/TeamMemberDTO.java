package com.cycrilabs.vuestra.persons.api.organizations.entity;

import java.time.LocalDate;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

/**
 * An employee in a team. Members whose employment ended stay in the team, see
 * {@link #endDate}.
 */
@Getter
@Setter
public class TeamMemberDTO {
    private UUID employmentId;
    private UUID personId;
    private String firstName;
    private String lastName;
    private String email;
    private String jobTitle;
    private LocalDate endDate;
}
