package com.cycrilabs.vuestra.agentsessions.core.sessions.entity;

import java.util.UUID;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkType;

/**
 * What a link points to, in the normalized form that is stored and compared.
 *
 * @param url
 *         the normalized URL of a GitHub issue or pull request, otherwise {@code null}
 * @param issueId
 *         the ID of a Vuestra issue, otherwise {@code null}
 */
public record LinkTarget(AgentSessionLinkType type, String url, UUID issueId) {
    public static LinkTarget vuestraIssue(final UUID issueId) {
        return new LinkTarget(AgentSessionLinkType.VUESTRA_ISSUE, null, issueId);
    }
}
