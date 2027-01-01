package com.cycrilabs.vuestra.orchestrator.api.business.command.agentsessions.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.acl.ext.dto.TransferOwnershipDTO;
import com.cycrilabs.vuestra.acl.ext.dto.UpdateAccessDTO;
import com.cycrilabs.vuestra.agentsessions.api.files.entity.AgentSessionFileDTO;
import com.cycrilabs.vuestra.agentsessions.api.files.entity.StoreAgentSessionFilesDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.InvalidAgentSessionException;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StoreAgentSessionDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.UploadedFile;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

public interface AgentSessionsCommandService {
    /**
     * Create the current person's session with the external ID, or replace its metadata and
     * the links from earlier uploads if there is one. Links changed by hand stay as they are.
     *
     * @return the stored session
     */
    ProcessResponseDTO<AgentSessionDTO> store(
            @NotNull @Valid final ProcessRequestDTO<StoreAgentSessionDTO> request);

    /**
     * Delete a session with its files for good; requires {@code MANAGE}.
     */
    ProcessResponseDTO<Void> delete(final UUID id);

    /**
     * Replace all files of a session; requires {@code WRITE}. If it fails, the previous files stay.
     *
     * @param request
     *         the descriptions of the files; may be {@code null} if the client sent none
     * @param contents
     *         the contents, in the same order
     * @return the stored files
     * @throws InvalidAgentSessionException
     *         if there are no files, the numbers differ, or a name, MIME type or hash is invalid
     */
    ProcessResponseDTO<ListDTO<AgentSessionFileDTO>> replaceFiles(final UUID id,
            final ProcessRequestDTO<StoreAgentSessionFilesDTO> request,
            @NotNull final List<UploadedFile> contents) throws DataNotFoundException;

    /**
     * Link a session to a Vuestra issue; requires {@code WRITE} on the session and {@code READ} on
     * the issue. Everything else of the session stays. Later uploads do not remove the link.
     */
    void linkIssue(final UUID id, final UUID issueId) throws DataNotFoundException;

    /**
     * Remove the link of a session to a Vuestra issue; requires {@code WRITE} on the session and
     * {@code READ} on the issue, or {@code MANAGE} on the session. Nothing happens if there is no
     * such link; otherwise later uploads do not bring it back.
     */
    void unlinkIssue(final UUID id, final UUID issueId) throws DataNotFoundException;

    /**
     * Replace visibility and entries of a session; requires {@code MANAGE}.
     *
     * @return the saved access, with names
     */
    AccessDTO updateAccess(final UUID id, @NotNull @Valid final UpdateAccessDTO request)
            throws DataNotFoundException;

    /**
     * Transfer the ownership of a session to the current person, one of the person's active
     * organizations or another person; requires {@code MANAGE}, which a person as
     * previous owner keeps; if an organization was the owner, the current person keeps it instead.
     *
     * @return the saved access, with names
     * @throws DuplicateEntityKeyException
     *         if the new owner already has a session with the same external ID
     */
    AccessDTO transferOwnership(final UUID id,
            @NotNull @Valid final TransferOwnershipDTO request)
            throws DataNotFoundException, DuplicateEntityKeyException;
}
