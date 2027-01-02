package com.cycrilabs.vuestra.agentsessions.api.sessions.boundary;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionReferencesDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionStatisticsDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionStatisticsRequestDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionsRequestDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.InvalidAgentSessionException;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StoreAgentSessionDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Sessions of AI agents. Storing and deleting sessions runs in process tasks; the orchestrator
 * checks the access before it starts the process, and finds out which of the projects and issues a
 * session refers to the caller may not read.
 */
public interface AgentSessionsService {
    /**
     * Check the rules of a session that concern more than one field, and its links.
     *
     * @throws InvalidAgentSessionException
     *         if the session violates a rule
     */
    void validate(@NotNull StoreAgentSessionDTO session);

    /**
     * Create the session of the person with the external ID, or update it if there is one. An
     * update replaces all metadata and the links that came from uploads. Links that were added or
     * removed by hand, see {@link #linkIssue} and {@link #unlinkIssue}, stay as they are, and so do
     * owner, visibility and ACL entries. Simultaneous calls for the same session run one after the
     * other.
     *
     * @param session
     *         the complete session
     * @param ownerId
     *         the person that owns the session
     * @param creator
     *         the creator of a new session
     * @param unreadable
     *         the references of the session that the owner may not read or that do not exist. The
     *         stored session may keep them, but not get them as new ones.
     * @return the stored session with its visible links, which may differ from those of the upload
     * @throws InvalidAgentSessionException
     *         if the session violates a rule
     * @throws DataNotFoundException
     *         if an unreadable reference is new; the stored session is unchanged
     */
    @NotNull
    AgentSessionDTO store(@NotNull StoreAgentSessionDTO session, @NotNull UUID ownerId,
            String creator, @NotNull AgentSessionReferencesDTO unreadable)
            throws DataNotFoundException;

    /**
     * Read the sessions the context may read.
     *
     * @throws InvalidAgentSessionException
     *         if the link filter or a sort field is invalid
     */
    @NotNull
    ListDTO<AgentSessionDTO> read(@NotNull AgentSessionsRequestDTO requestParams,
            @NotNull AccessContext context);

    /**
     * Summarize the sessions that {@link #read(AgentSessionsRequestDTO, AccessContext)} finds with
     * the same filters.
     *
     * @throws InvalidAgentSessionException
     *         if the period is missing, empty or too long, or the time zone, the interval or the
     *         link filter is invalid
     */
    @NotNull
    AgentSessionStatisticsDTO readStatistics(@NotNull AgentSessionStatisticsRequestDTO request,
            @NotNull AccessContext context);

    /**
     * Read a session the context may read, with the context's permission on it and the ID of its
     * parent, if that is stored and the context may read it too.
     */
    @NotNull
    AgentSessionDTO read(@NotNull UUID id, @NotNull AccessContext context)
            throws DataNotFoundException;

    /**
     * Link the session to a Vuestra issue; requires {@code WRITE}. Nothing else of the session
     * changes. The link then stays when an upload does not contain it, also if it came from an
     * upload before. Simultaneous changes of the same session run one after the other.
     *
     * @param issueReadable
     *         whether the context may read the issue; false also if it does not exist
     * @throws DataNotFoundException
     *         if the session or the issue does not exist or is not readable
     * @throws AccessDeniedException
     *         if the context may read the session but not change it
     */
    void linkIssue(@NotNull UUID id, @NotNull UUID issueId, boolean issueReadable,
            @NotNull AccessContext context) throws DataNotFoundException;

    /**
     * Remove the link of the session to a Vuestra issue; the counterpart of {@link #linkIssue} with
     * the same rules, except that with {@code MANAGE} the issue need not be readable, so that links
     * to deleted issues can be removed. Later uploads do not bring the link back.
     */
    void unlinkIssue(@NotNull UUID id, @NotNull UUID issueId, boolean issueReadable,
            @NotNull AccessContext context) throws DataNotFoundException;

    /**
     * Delete a session with its files for good. Sessions that name it as parent stay.
     */
    void delete(@NotNull UUID id) throws DataNotFoundException;
}
