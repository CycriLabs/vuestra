package com.cycrilabs.vuestra.persons.api.organizations.entity;

import java.util.UUID;

/**
 * A team an employee belongs to.
 */
public record TeamRefDTO(UUID id, String name) {
}
