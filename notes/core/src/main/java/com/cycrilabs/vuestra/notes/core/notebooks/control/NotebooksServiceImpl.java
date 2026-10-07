package com.cycrilabs.vuestra.notes.core.notebooks.control;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.notes.api.notebooks.boundary.NotebooksService;
import com.cycrilabs.vuestra.notes.api.notebooks.entity.CreateNotebookDTO;
import com.cycrilabs.vuestra.notes.api.notebooks.entity.NotebookDTO;
import com.cycrilabs.vuestra.notes.api.notebooks.entity.UpdateNotebookDTO;
import com.cycrilabs.vuestra.notes.core.notebooks.boundary.NotebooksRepository;
import com.cycrilabs.vuestra.notes.core.notebooks.entity.Notebook;
import com.cycrilabs.vuestra.notes.core.notes.boundary.NotesRepository;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class NotebooksServiceImpl implements NotebooksService {
    private final AuthenticatedUser authenticatedUser;
    private final NotebooksRepository repository;
    private final NotesRepository notesRepository;
    private final NotebookMapper mapper;

    @Override
    public ListDTO<NotebookDTO> readAll() {
        final List<Notebook> notebooks = repository.findAll(authenticatedUser.getCreator());
        final Map<UUID, Long> noteCounts = notesRepository.countByNotebook(
                notebooks.stream().map(Notebook::getId).toList(), LocalDateTime.now());
        final List<NotebookDTO> result = notebooks.stream()
                .map(notebook -> toDTO(notebook, noteCounts.getOrDefault(notebook.getId(), 0L)))
                .toList();
        return new ListDTO<>(result, Long.valueOf(result.size()));
    }

    @Override
    public NotebookDTO read(final UUID id) throws DataNotFoundException {
        return toDTO(repository.findById(id, authenticatedUser.getCreator()));
    }

    @Override
    public NotebookDTO create(final CreateNotebookDTO payload) throws DataNotFoundException {
        if (payload.getParentId() != null) {
            repository.findById(payload.getParentId(), authenticatedUser.getCreator());
        }
        final Notebook entity = mapper.fromDTO(payload);
        repository.persist(entity);
        return toDTO(entity, 0L);
    }

    @Override
    public NotebookDTO update(final UUID id, final UpdateNotebookDTO payload)
            throws DataNotFoundException {
        final Notebook entity = repository.findById(id, authenticatedUser.getCreator());
        if (payload.isClearParent()) {
            entity.setParentId(null);
        } else if (payload.getParentId() != null) {
            if (!isValidParent(id, payload.getParentId())) {
                throw new IllegalArgumentException("A notebook cannot be moved into itself");
            }
            entity.setParentId(payload.getParentId());
        }
        if (payload.getName() != null && !payload.getName().isBlank()) {
            entity.setName(payload.getName());
        }
        if (payload.getColor() != null) {
            entity.setColor(payload.getColor());
        }
        if (payload.getIcon() != null) {
            entity.setIcon(payload.getIcon());
        }
        if (payload.getOrderIndex() != null) {
            entity.setOrderIndex(payload.getOrderIndex().intValue());
        }
        return toDTO(entity);
    }

    @Override
    public boolean isValidParent(final UUID id, final UUID parentId)
            throws DataNotFoundException {
        final String user = authenticatedUser.getCreator();
        final Set<UUID> visited = new HashSet<>();
        UUID current = parentId;
        while (current != null && visited.add(current)) {
            if (current.equals(id)) {
                return false;
            }
            current = repository.findById(current, user).getParentId();
        }
        return true;
    }

    @Override
    public void delete(final UUID id) throws DataNotFoundException {
        final Notebook entity = repository.findById(id, authenticatedUser.getCreator());
        notesRepository.clearNotebook(id);
        repository.moveChildren(id, entity.getParentId());
        repository.remove(entity);
    }

    private NotebookDTO toDTO(final Notebook entity) {
        final Map<UUID, Long> noteCounts =
                notesRepository.countByNotebook(List.of(entity.getId()), LocalDateTime.now());
        return toDTO(entity, noteCounts.getOrDefault(entity.getId(), 0L));
    }

    private NotebookDTO toDTO(final Notebook entity, final Long noteCount) {
        final NotebookDTO dto = mapper.toDTO(entity);
        dto.setNoteCount(noteCount.longValue());
        return dto;
    }
}
