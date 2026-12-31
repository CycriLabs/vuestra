package com.cycrilabs.vuestra.agentsessions.api.sessions.entity;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A link from a session to the work it belongs to.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AgentSessionLinkDTO {
    @NotNull
    private AgentSessionLinkType type;
    /**
     * URL of the GitHub issue or pull request; missing for a Vuestra issue. It is stored in a
     * normalized form, e.g. {@code https://github.com/owner/repository/pull/12}.
     */
    private String url;
    /**
     * ID of the Vuestra issue; missing for GitHub links.
     */
    private UUID issueId;
}
