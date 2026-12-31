package com.cycrilabs.vuestra.agentsessions.core.files.control;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import org.hibernate.engine.jdbc.proxy.BlobProxy;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.control.AccessGuard;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.agentsessions.api.files.boundary.AgentSessionFilesService;
import com.cycrilabs.vuestra.agentsessions.api.files.entity.AgentSessionFileContent;
import com.cycrilabs.vuestra.agentsessions.api.files.entity.AgentSessionFileDTO;
import com.cycrilabs.vuestra.agentsessions.api.files.entity.StoreAgentSessionFileDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.InvalidAgentSessionException;
import com.cycrilabs.vuestra.agentsessions.core.files.boundary.AgentSessionFilesRepository;
import com.cycrilabs.vuestra.agentsessions.core.files.entity.AgentSessionFile;
import com.cycrilabs.vuestra.agentsessions.core.sessions.boundary.AgentSessionsRepository;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSession;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional(dontRollbackOn = { DataNotFoundException.class, AccessDeniedException.class,
        InvalidAgentSessionException.class })
@RequestScoped
public class AgentSessionFilesServiceImpl implements AgentSessionFilesService {
    private static final String DEFAULT_MIME_TYPE = "application/octet-stream";

    private final AgentSessionsRepository sessionsRepository;
    private final AgentSessionFilesRepository repository;
    private final AgentSessionFileMapper mapper;

    @Override
    public ListDTO<AgentSessionFileDTO> replace(final UUID sessionId,
            final List<StoreAgentSessionFileDTO> files,
            final List<AgentSessionFileContent> contents, final String creator,
            final AccessContext context) throws DataNotFoundException {
        // under the lock, so that uploads and a deletion of the session run one after the other
        final AgentSession session = require(sessionsRepository.findByIdForUpdate(sessionId),
                context, Permission.WRITE);
        AgentSessionFileValidator.validate(files, contents);
        repository.deleteBySession(sessionId);
        for (int i = 0; i < files.size(); i++) {
            store(session, files.get(i), contents.get(i), creator);
        }
        return toDTO(repository.findBySession(sessionId));
    }

    @Override
    public ListDTO<AgentSessionFileDTO> readAll(final UUID sessionId, final AccessContext context)
            throws DataNotFoundException {
        require(sessionsRepository.findById(sessionId), context, Permission.READ);
        return toDTO(repository.findBySession(sessionId));
    }

    @Override
    public AgentSessionFileDTO read(final UUID sessionId, final UUID id,
            final AccessContext context) throws DataNotFoundException {
        return mapper.toDTO(find(sessionId, id, context));
    }

    @Override
    public void writeContent(final UUID sessionId, final UUID id, final AccessContext context,
            final OutputStream outputStream) throws DataNotFoundException {
        final AgentSessionFile file = find(sessionId, id, context);
        try (InputStream content = file.getContent().getBinaryStream()) {
            content.transferTo(outputStream);
        } catch (final SQLException e) {
            throw new IllegalStateException(e);
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void store(final AgentSession session, final StoreAgentSessionFileDTO description,
            final AgentSessionFileContent content, final String creator) {
        try (InputStream stream = Files.newInputStream(content.path())) {
            final AgentSessionFile file = new AgentSessionFile();
            file.setCreator(creator);
            file.setSession(session);
            file.setName(description.getName());
            file.setMimeType(description.getMimeType() == null
                                     || description.getMimeType().isBlank()
                             ? DEFAULT_MIME_TYPE
                             : description.getMimeType());
            file.setSize(content.size());
            file.setSha256(content.sha256());
            file.setContent(BlobProxy.generateProxy(stream, content.size()));
            repository.persist(file);
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private AgentSessionFile find(final UUID sessionId, final UUID id,
            final AccessContext context) throws DataNotFoundException {
        require(sessionsRepository.findById(sessionId), context, Permission.READ);
        return repository.find(sessionId, id);
    }

    private static AgentSession require(final AgentSession session, final AccessContext context,
            final Permission required) throws DataNotFoundException {
        AccessGuard.require(session, session.getAclEntries(), context, required,
                AgentSession.NAME, session.getId());
        return session;
    }

    private ListDTO<AgentSessionFileDTO> toDTO(final List<AgentSessionFile> files) {
        return new ListDTO<>(files.stream().map(mapper::toDTO).toList(),
                Long.valueOf(files.size()));
    }
}
