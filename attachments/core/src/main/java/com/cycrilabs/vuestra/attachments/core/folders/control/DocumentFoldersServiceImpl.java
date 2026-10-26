package com.cycrilabs.vuestra.attachments.core.folders.control;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.folders.boundary.DocumentFoldersService;
import com.cycrilabs.vuestra.attachments.api.folders.entity.CreateDocumentFolderDTO;
import com.cycrilabs.vuestra.attachments.api.folders.entity.DocumentFolderDTO;
import com.cycrilabs.vuestra.attachments.api.folders.entity.UpdateDocumentFolderDTO;
import com.cycrilabs.vuestra.attachments.core.attachments.boundary.AttachmentsRepository;
import com.cycrilabs.vuestra.attachments.core.folders.boundary.DocumentFoldersRepository;
import com.cycrilabs.vuestra.attachments.core.folders.entity.DocumentFolder;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class DocumentFoldersServiceImpl implements DocumentFoldersService {
    private final AuthenticatedUser authenticatedUser;
    private final DocumentFoldersRepository repository;
    private final AttachmentsRepository attachmentsRepository;
    private final DocumentFolderMapper mapper;

    @Override
    public ListDTO<DocumentFolderDTO> readAll() {
        final List<DocumentFolder> folders = repository.findAll();
        final Map<UUID, Long> counts = attachmentsRepository.countByFolder(folders.stream()
                .map(DocumentFolder::getId)
                .toList());
        final List<DocumentFolderDTO> result = folders.stream()
                .map(folder -> mapper.toDTO(folder,
                        counts.getOrDefault(folder.getId(), Long.valueOf(0L)).longValue()))
                .toList();
        return new ListDTO<>(result, Long.valueOf(result.size()));
    }

    @Override
    public DocumentFolderDTO read(final UUID id) throws DataNotFoundException {
        final DocumentFolder entity = repository.findById(id);
        return mapper.toDTO(entity, countDocuments(id));
    }

    @Override
    public DocumentFolderDTO create(final CreateDocumentFolderDTO payload)
            throws DataNotFoundException {
        if (payload.getParentId() != null) {
            repository.findById(payload.getParentId());
        }
        final DocumentFolder entity = mapper.fromDTO(payload);
        entity.setName(entity.getName().trim());
        entity.setCreator(authenticatedUser.getCreator());
        repository.persist(entity);
        return mapper.toDTO(entity, 0L);
    }

    @Override
    public DocumentFolderDTO update(final UUID id, final UpdateDocumentFolderDTO payload)
            throws DataNotFoundException {
        final DocumentFolder entity = repository.findById(id);
        if (payload.isClearParent()) {
            entity.setParentId(null);
        } else if (payload.getParentId() != null) {
            if (!isValidParent(id, payload.getParentId())) {
                throw new IllegalArgumentException(
                        "A folder cannot be moved into itself or one of its subfolders");
            }
            entity.setParentId(payload.getParentId());
        }
        mapper.patchEntity(payload, entity);
        entity.setName(entity.getName().trim());
        return mapper.toDTO(entity, countDocuments(id));
    }

    @Override
    public boolean isValidParent(final UUID id, final UUID parentId)
            throws DataNotFoundException {
        return FolderHierarchy.isValidParent(id, parentId,
                folderId -> repository.findById(folderId).getParentId());
    }

    @Override
    public void delete(final UUID id) throws DataNotFoundException {
        final DocumentFolder entity = repository.findById(id);
        attachmentsRepository.moveToFolder(id, entity.getParentId());
        repository.moveChildren(id, entity.getParentId());
        repository.remove(entity);
    }

    private long countDocuments(final UUID id) {
        return attachmentsRepository.countByFolder(List.of(id))
                .getOrDefault(id, Long.valueOf(0L))
                .longValue();
    }
}
