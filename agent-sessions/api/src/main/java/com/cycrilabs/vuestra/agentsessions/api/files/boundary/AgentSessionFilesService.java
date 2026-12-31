package com.cycrilabs.vuestra.agentsessions.api.files.boundary;

import java.io.OutputStream;
import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.agentsessions.api.files.entity.AgentSessionFileContent;
import com.cycrilabs.vuestra.agentsessions.api.files.entity.AgentSessionFileDTO;
import com.cycrilabs.vuestra.agentsessions.api.files.entity.StoreAgentSessionFileDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.InvalidAgentSessionException;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * The files of agent sessions, such as transcripts. They are stored and returned byte by byte as
 * they were uploaded and never interpreted. Sessions the context may not read are not found.
 */
public interface AgentSessionFilesService {
    /**
     * Replace all files of a session; requires {@code WRITE}. If it fails, the previous files stay.
     * Simultaneous calls for the same session run one after the other.
     *
     * @param files
     *         the descriptions of the files
     * @param contents
     *         the contents, in the same order
     * @param creator
     *         the creator of the files
     * @return the stored files
     * @throws InvalidAgentSessionException
     *         if there are no files, the numbers differ, or a name, MIME type or hash is invalid
     * @throws AccessDeniedException
     *         if the context may only read the session
     */
    @NotNull
    ListDTO<AgentSessionFileDTO> replace(@NotNull UUID sessionId,
            List<StoreAgentSessionFileDTO> files, @NotNull List<AgentSessionFileContent> contents,
            String creator, @NotNull AccessContext context) throws DataNotFoundException;

    /**
     * The files of a session, ordered by name; requires {@code READ}.
     */
    @NotNull
    ListDTO<AgentSessionFileDTO> readAll(@NotNull UUID sessionId, @NotNull AccessContext context)
            throws DataNotFoundException;

    /**
     * A file of a session; requires {@code READ}. Files of other sessions are not found.
     */
    @NotNull
    AgentSessionFileDTO read(@NotNull UUID sessionId, @NotNull UUID id,
            @NotNull AccessContext context) throws DataNotFoundException;

    /**
     * Write the content of a file of a session to the stream; requires {@code READ}.
     */
    void writeContent(@NotNull UUID sessionId, @NotNull UUID id, @NotNull AccessContext context,
            @NotNull OutputStream outputStream) throws DataNotFoundException;
}
