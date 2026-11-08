package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.util.UUID;

/**
 * An organization that the current person and a colleague both belong to.
 */
public record ColleagueOrganizationDTO(UUID id, String name) {
}
