package com.cycrilabs.vuestra.persons.api.organizations.entity;

import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

/**
 * A team of employees of an organization. Lists of teams leave out {@link #members}.
 */
@Getter
@Setter
public class TeamDTO {
    private UUID id;
    private UUID organizationId;
    private String name;
    private String description;
    private long memberCount;
    /**
     * Members ordered by last and first name; only set when reading a single team.
     */
    private List<TeamMemberDTO> members;
}
