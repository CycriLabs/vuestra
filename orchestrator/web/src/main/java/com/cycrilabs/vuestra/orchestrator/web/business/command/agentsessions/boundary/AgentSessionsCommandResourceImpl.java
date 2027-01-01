package com.cycrilabs.vuestra.orchestrator.web.business.command.agentsessions.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import org.jboss.resteasy.reactive.multipart.FileUpload;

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
import com.cycrilabs.vuestra.jax.rs.ext.mappers.PayloadTooLargeException;
import com.cycrilabs.vuestra.orchestrator.api.business.command.agentsessions.boundary.AgentSessionsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.agentsessions.boundary.AgentSessionsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.agentsessions.entity.UploadAgentSessionFilesRequestDTO;
import com.cycrilabs.vuestra.orchestrator.web.business.command.access.boundary.AccessErrors;
import com.cycrilabs.vuestra.orchestrator.web.infrastructure.UploadedFiles;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class AgentSessionsCommandResourceImpl implements AgentSessionsCommandResource {
    private final AgentSessionsCommandService service;

    @Override
    public ProcessResponseDTO<AgentSessionDTO> store(
            final ProcessRequestDTO<StoreAgentSessionDTO> request) {
        return service.store(request);
    }

    @Override
    public ProcessResponseDTO<Void> delete(final UUID id) {
        return service.delete(id);
    }

    @Override
    public ProcessResponseDTO<ListDTO<AgentSessionFileDTO>> replaceFiles(final UUID id,
            final UploadAgentSessionFilesRequestDTO request) {
        final List<FileUpload> files =
                request.getFiles() == null ? List.of() : request.getFiles();
        if (files.stream().mapToLong(FileUpload::size).sum()
                > StoreAgentSessionFilesDTO.MAX_TOTAL_SIZE) {
            throw new PayloadTooLargeException(
                    "The files exceed the maximum size of 100 MB together");
        }
        try {
            return service.replaceFiles(id, request.getPayload(),
                    files.stream().map(UploadedFiles::of).toList());
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidAgentSessionException e) {
            throw AgentSessionErrors.badRequest(e);
        }
    }

    @Override
    public void linkIssue(final UUID id, final UUID issueId) {
        AccessErrors.answer(() -> {
            service.linkIssue(id, issueId);
            return null;
        });
    }

    @Override
    public void unlinkIssue(final UUID id, final UUID issueId) {
        AccessErrors.answer(() -> {
            service.unlinkIssue(id, issueId);
            return null;
        });
    }

    @Override
    public AccessDTO updateAccess(final UUID id, final UpdateAccessDTO request) {
        return AccessErrors.answer(() -> service.updateAccess(id, request));
    }

    @Override
    public AccessDTO transferOwnership(final UUID id, final TransferOwnershipDTO request) {
        return AccessErrors.answer(() -> service.transferOwnership(id, request));
    }
}
