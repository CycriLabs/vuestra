package com.cycrilabs.vuestra.agentsessions.core.sessions.control;

import java.text.MessageFormat;
import java.util.UUID;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionReferencesDTO;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSession;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * The rule for the project and the Vuestra issues of an upload: a session may keep references its
 * owner can no longer read, so that a deleted issue does not block later uploads, but new ones have
 * to be readable. A link that was removed by hand is not new either: the tool may still send it,
 * and it stays hidden.
 */
final class SessionReferences {
    private SessionReferences() {
    }

    /**
     * @param stored
     *         the session before the upload, without references if it is new
     * @param unreadable
     *         the references of the upload that are not readable
     * @throws DataNotFoundException
     *         if an unreadable reference is new; the same for one that does not exist
     */
    static void requireNoneNew(final AgentSession stored,
            final AgentSessionReferencesDTO unreadable) throws DataNotFoundException {
        final String projectSlug = unreadable.getProjectSlug();
        if (projectSlug != null && !projectSlug.equals(stored.getProjectSlug())) {
            throw notFound("Project", projectSlug);
        }
        for (final UUID issueId : unreadable.getIssueIds()) {
            if (stored.getLinks().stream()
                    .noneMatch(link -> issueId.equals(link.getIssueId()))) {
                throw notFound("Issue", issueId);
            }
        }
    }

    static DataNotFoundException notFound(final String name, final Object id) {
        return new DataNotFoundException(
                MessageFormat.format("{0} \"{1}\" not found.", name, id));
    }
}
