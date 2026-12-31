package com.cycrilabs.vuestra.agentsessions.api.sessions.boundary;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionsRequestDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.InvalidAgentSessionException;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StoreAgentSessionDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Sessions of AI agents. Storing and deleting sessions runs in process tasks; the orchestrator
 * checks the access before it starts the process, and that the caller may read the project and the
 * issues a session refers to.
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
     * update replaces all metadata and links; owner, visibility and ACL entries stay. Simultaneous
     * calls for the same session run one after the other.
     *
     * @param session
     *         the complete session
     * @param ownerId
     *         the person that owns the session
     * @param creator
     *         the creator of a new session
     * @throws InvalidAgentSessionException
     *         if the session violates a rule
     */
    @NotNull
    AgentSessionDTO store(@NotNull StoreAgentSessionDTO session, @NotNull UUID ownerId,
            String creator);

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
     * Read a session the context may read, with the context's permission on it.
     */
    @NotNull
    AgentSessionDTO read(@NotNull UUID id, @NotNull AccessContext context)
            throws DataNotFoundException;

    /**
     * Delete a session for good. Sessions that name it as parent stay.
     */
    void delete(@NotNull UUID id) throws DataNotFoundException;
}
