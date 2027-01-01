package com.cycrilabs.vuestra.notes.core.notebooks.control;

import java.time.Instant;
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
        final String user = authenticatedUser.getCreator();
        if (user == null) {
            return new ListDTO<>(List.of(), 0L);
        }
        final List<Notebook> notebooks = repository.findAll(user);
        final Map<UUID, Long> noteCounts = notesRepository.countByNotebook(
                notebooks.stream()
                        .map(Notebook::getId)
                        .toList(), Instant.now());
        final List<NotebookDTO> result = notebooks.stream()
                .map(notebook -> mapper.toDTO(notebook,
                        noteCounts.getOrDefault(notebook.getId(), Long.valueOf(0L)).longValue()))
                .toList();
        return new ListDTO<>(result, Long.valueOf(result.size()));
    }

    @Override
    public NotebookDTO read(final UUID id) throws DataNotFoundException {
        final Notebook entity = repository.findById(id, authenticatedUser.getCreator());
        return mapper.toDTO(entity, countNotes(entity.getId()));
    }

    @Override
    public NotebookDTO create(final CreateNotebookDTO payload) throws DataNotFoundException {
        if (payload.getParentId() != null) {
            repository.findById(payload.getParentId(), authenticatedUser.getCreator());
        }
        final Notebook entity = mapper.fromDTO(payload);
        repository.persist(entity);
        return mapper.toDTO(entity, 0L);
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
        mapper.patchEntity(payload, entity);
        return mapper.toDTO(entity, countNotes(entity.getId()));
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

    private long countNotes(final UUID id) {
        return notesRepository.countByNotebook(List.of(id), Instant.now())
                .getOrDefault(id, Long.valueOf(0L))
                .longValue();
    }
}
