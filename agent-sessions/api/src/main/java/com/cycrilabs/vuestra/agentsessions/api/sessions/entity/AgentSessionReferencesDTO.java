package com.cycrilabs.vuestra.agentsessions.api.sessions.entity;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A project and Vuestra issues a session refers to.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AgentSessionReferencesDTO {
    /**
     * Slug of the project; {@code null} for none.
     */
    private String projectSlug;
    private Set<UUID> issueIds = new LinkedHashSet<>();
}
