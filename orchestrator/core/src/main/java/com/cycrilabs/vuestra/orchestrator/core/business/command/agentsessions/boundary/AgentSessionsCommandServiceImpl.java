package com.cycrilabs.vuestra.orchestrator.core.business.command.agentsessions.boundary;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.acl.ext.dto.TransferOwnershipDTO;
import com.cycrilabs.vuestra.acl.ext.dto.UpdateAccessDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.PrincipalType;
import com.cycrilabs.vuestra.agentsessions.api.access.boundary.AgentSessionAccessService;
import com.cycrilabs.vuestra.agentsessions.api.files.boundary.AgentSessionFilesService;
import com.cycrilabs.vuestra.agentsessions.api.files.entity.AgentSessionFileContent;
import com.cycrilabs.vuestra.agentsessions.api.files.entity.AgentSessionFileDTO;
import com.cycrilabs.vuestra.agentsessions.api.files.entity.StoreAgentSessionFilesDTO;
import com.cycrilabs.vuestra.agentsessions.api.permissions.AgentSessionsPermissions;
import com.cycrilabs.vuestra.agentsessions.api.sessions.boundary.AgentSessionsService;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StoreAgentSessionDTO;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.control.ProcessVariableConverter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseMetadataDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.agentsessions.boundary.AgentSessionsCommandService;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.UploadedFile;
import com.cycrilabs.vuestra.orchestrator.core.business.command.agentsessions.control.AgentSessionReferences;
import com.cycrilabs.vuestra.orchestrator.core.business.command.agentsessions.control.DeleteAgentSessionProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.agentsessions.control.StoreAgentSessionProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.agentsessions.entity.AgentSessionProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.shared.control.ContentHashes;
import com.cycrilabs.vuestra.orchestrator.core.business.query.agentsessions.control.AgentSessionAccess;
import com.cycrilabs.vuestra.orchestrator.core.business.query.agentsessions.control.SharedSessionReferences;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.access.Principals;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

@RequiredArgsConstructor
@RequestScoped
public class AgentSessionsCommandServiceImpl implements AgentSessionsCommandService {
    private final AgentSessionAccess access;
    private final AgentSessionAccessService accessService;
    private final AgentSessionFilesService filesService;
    private final AgentSessionReferences references;
    private final SharedSessionReferences sharedReferences;
    private final AgentSessionsService service;
    private final AuthenticatedUser authenticatedUser;
    private final Principals principals;
    private final ProcessVariableConverter variableConverter;
    private final ProcessStarter processStarter;

    @RolesAllowed(AgentSessionsPermissions.AGENT_SESSIONS_CREATE)
    @Override
    public ProcessResponseDTO<AgentSessionDTO> store(
            final ProcessRequestDTO<StoreAgentSessionDTO> request) {
        final UUID ownerId = access.context().requirePersonId();
        return processStarter.startProcess(StoreAgentSessionProcess.class, request,
                Map.of(AgentSessionProcessConstants.OWNER_ID, ownerId,
                        AgentSessionProcessConstants.UNREADABLE_REFERENCES,
                        variableConverter.serialize(
                                references.unreadable(request.getData()))));
    }

    @Override
    public ProcessResponseDTO<Void> delete(final UUID id) {
        access.requireSession(id, Permission.MANAGE);
        return processStarter.startProcess(DeleteAgentSessionProcess.class,
                Map.of(ProcessConstants.ENTITY_ID, id));
    }

    @Override
    public ProcessResponseDTO<ListDTO<AgentSessionFileDTO>> replaceFiles(final UUID id,
            final ProcessRequestDTO<StoreAgentSessionFilesDTO> request,
            final List<UploadedFile> contents) throws DataNotFoundException {
        // before the hashes are computed; checked again when the files are stored
        access.requireSession(id, Permission.WRITE);
        final StoreAgentSessionFilesDTO data = request == null ? null : request.getData();
        final ProcessResponseDTO<ListDTO<AgentSessionFileDTO>> response =
                new ProcessResponseDTO<>();
        response.setMetadata(new ProcessResponseMetadataDTO());
        response.setData(filesService.replace(id, data == null ? null : data.getFiles(),
                contents.stream()
                        .map(content -> new AgentSessionFileContent(content.path(),
                                content.size(), ContentHashes.sha256(content)))
                        .toList(),
                authenticatedUser.getCreator(), access.context()));
        return response;
    }

    @Override
    public void linkIssue(final UUID id, final UUID issueId) throws DataNotFoundException {
        service.linkIssue(id, issueId, sharedReferences.isReadable(issueId), access.context());
    }

    @Override
    public void unlinkIssue(final UUID id, final UUID issueId) throws DataNotFoundException {
        service.unlinkIssue(id, issueId, sharedReferences.isReadable(issueId), access.context());
    }

    @Override
    public AccessDTO updateAccess(final UUID id, final UpdateAccessDTO request)
            throws DataNotFoundException {
        final AccessContext context = access.context();
        principals.requireAddedPersons(accessService.readAccess(id, context),
                request.getEntries());
        return principals.resolve(accessService.updateAccess(id, request, context));
    }

    @Override
    public AccessDTO transferOwnership(final UUID id, final TransferOwnershipDTO request)
            throws DataNotFoundException, DuplicateEntityKeyException {
        access.requireSession(id, Permission.MANAGE);
        if (request.getOwnerType() == PrincipalType.PERSON) {
            principals.requirePersons(Set.of(request.getOwnerId()));
        }
        return principals.resolve(accessService.transferOwnership(id, request,
                access.context()));
    }
}
