package com.cycrilabs.vuestra.agentsessions.core.sessions.control;

import java.time.Instant;
import java.util.UUID;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.control.AccessGuard;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSession;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.LinkTarget;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Adds and removes the link of a session to a single Vuestra issue. Both need {@code WRITE} on the
 * session and a readable issue. Whether the link exists is never part of a refusal, as the user
 * must not learn that the session refers to an issue they may not read.
 */
final class IssueLinks {
    private IssueLinks() {
    }

    static void link(final AgentSession session, final UUID issueId, final boolean issueReadable,
            final AccessContext context) throws DataNotFoundException {
        requireWritable(session, context);
        if (!issueReadable) {
            throw SessionReferences.notFound("Issue", issueId);
        }
        if (session.addLink(LinkTarget.vuestraIssue(issueId))) {
            session.setUpdated(Instant.now());
        }
    }

    /**
     * Users with {@code MANAGE} see all links of the session, so they may also remove those to
     * issues that were deleted or that they may not read.
     */
    static void unlink(final AgentSession session, final UUID issueId,
            final boolean issueReadable, final AccessContext context)
            throws DataNotFoundException {
        final Permission permission = requireWritable(session, context);
        if (!issueReadable && !permission.includes(Permission.MANAGE)) {
            throw SessionReferences.notFound("Issue", issueId);
        }
        if (session.removeLink(LinkTarget.vuestraIssue(issueId))) {
            session.setUpdated(Instant.now());
        }
    }

    private static Permission requireWritable(final AgentSession session,
            final AccessContext context) throws DataNotFoundException {
        return AccessGuard.require(session, session.getAclEntries(), context, Permission.WRITE,
                AgentSession.NAME, session.getId());
    }
}
