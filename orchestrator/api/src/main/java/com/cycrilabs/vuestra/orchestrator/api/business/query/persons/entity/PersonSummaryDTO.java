package com.cycrilabs.vuestra.orchestrator.api.business.query.persons.entity;

import java.util.UUID;

/**
 * A person as shown in lists, pickers and avatars.
 *
 * @param email
 *         only for the current person and their colleagues; {@code null} for others and for persons
 *         without email
 */
public record PersonSummaryDTO(UUID id, String firstName, String lastName, String email) {
}
