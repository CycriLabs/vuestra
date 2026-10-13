package com.cycrilabs.vuestra.notes.core.notes.control;

import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.notes.api.notes.boundary.NotesService;
import com.cycrilabs.vuestra.notes.api.notes.entity.CreateNoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.CreateNoteVersionDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteStatus;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteSummaryDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteType;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteVersionDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteVersionKind;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteVersionSummaryDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NotesFilterRequestDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.TagDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.UpdateNoteDTO;
import com.cycrilabs.vuestra.notes.core.notes.boundary.NotesRepository;
import com.cycrilabs.vuestra.notes.core.notes.entity.Note;
import com.cycrilabs.vuestra.notes.core.notes.entity.NoteVersion;
import com.cycrilabs.vuestra.notes.core.notes.entity.NoteVisit;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class NotesServiceImpl implements NotesService {
    private static final String RESTORE_LABEL = "Before restore";
    private static final int DEFAULT_RECENT_TOP = 20;

    private final AuthenticatedUser authenticatedUser;
    private final NotesRepository repository;
    private final NoteMapper mapper;

    @Override
    public NoteDTO create(final CreateNoteDTO payload) {
        final Note entity = mapper.fromDTO(payload);
        entity.setType(Objects.requireNonNullElse(payload.getType(), NoteType.PAGE));
        entity.setPlainText(payload.getPlainText() != null
                            ? payload.getPlainText()
                            : NotePlainText.fromHtml(payload.getContent()));
        entity.getTags().addAll(TagNormalizer.normalize(payload.getTags()));
        repository.persist(entity);
        // the ID is required to exclude links to the note itself
        entity.getLinkedNoteIds().addAll(NoteLinkExtractor.extract(entity.getId(),
                entity.getContent(), entity.getBody()));
        return mapper.toDTO(entity);
    }

    @Override
    public ListDTO<NoteDTO> readAll(final PageRequestDTO listRequestParam) {
        final String user = authenticatedUser.getCreator();
        final List<NoteDTO> result =
                repository.findAll(user, listRequestParam.getTop(), listRequestParam.getSkip())
                        .map(mapper::toDTO)
                        .toList();
        final Long count = repository.count(user);
        return new ListDTO<>(result, count);
    }

    @Override
    public NoteDTO read(final UUID id) throws DataNotFoundException {
        return mapper.toDTO(findVisible(id));
    }

    @Override
    public void update(final UUID id, final UpdateNoteDTO payload) throws DataNotFoundException {
        final Note entity = findVisible(id);

        final boolean nameChanged = changes(payload.getName(), entity.getName());
        final boolean contentChanged = changes(payload.getContent(), entity.getContent());
        final boolean bodyChanged = changes(payload.getBody(), entity.getBody());
        final LocalDateTime now = LocalDateTime.now();
        if (AutoVersionPolicy.shouldSnapshot(nameChanged || contentChanged || bodyChanged,
                repository.findLatestVersionCreated(id), now)) {
            createSnapshot(entity, NoteVersionKind.AUTO, null);
        }

        mapper.patchDTO(payload, entity);
        if (payload.isClearNotebook()) {
            entity.setNotebookId(null);
        } else if (payload.getNotebookId() != null) {
            entity.setNotebookId(payload.getNotebookId());
        }
        if (payload.getPinned() != null) {
            entity.setPinned(payload.getPinned().booleanValue());
        }
        if (payload.getTags() != null) {
            entity.getTags().clear();
            entity.getTags().addAll(TagNormalizer.normalize(payload.getTags()));
        }
        if (payload.getBody() != null) {
            entity.setBody(payload.getBody());
        }
        if (payload.isClearExpiry()) {
            entity.setExpiresAt(null);
        } else if (payload.getExpiresAt() != null) {
            entity.setExpiresAt(payload.getExpiresAt());
        }
        if (payload.getType() != null) {
            entity.setType(payload.getType());
        }

        if (payload.getPlainText() != null) {
            entity.setPlainText(payload.getPlainText());
        } else if (contentChanged) {
            entity.setPlainText(NotePlainText.fromHtml(entity.getContent()));
        }
        if (contentChanged || bodyChanged) {
            updateLinks(entity);
        }
    }

    @Override
    public void delete(final UUID id) throws DataNotFoundException {
        final Note entity = findVisible(id);
        entity.setStatus(NoteStatus.DELETED);
    }

    @Override
    public ListDTO<NoteDTO> readNotesForBusinessEntity(final String businessModule,
            final String businessType, final String businessIdentifier,
            final PageRequestDTO listRequestParam) {
        final List<NoteDTO> result = repository.findAllForBusinessEntity(businessModule,
                        businessType, businessIdentifier, listRequestParam.getTop(),
                        listRequestParam.getSkip())
                .map(mapper::toDTO)
                .toList();
        final Long count = repository.countForBusinessEntity(businessModule, businessType,
                businessIdentifier);
        return new ListDTO<>(result, count);
    }

    @Override
    public ListDTO<NoteSummaryDTO> readSummaries(final NotesFilterRequestDTO filter) {
        final String user = authenticatedUser.getCreator();
        final LocalDateTime now = LocalDateTime.now();
        final List<String> searchWords = SearchTerms.words(filter.getSearch());
        final List<Note> notes = repository.findSummaries(filter, searchWords, user, now);
        final Long count = repository.countSummaries(filter, searchWords, user, now);
        return new ListDTO<>(toSummaries(notes, searchWords, user), count);
    }

    @Override
    public ListDTO<NoteSummaryDTO> readRecent(final PageRequestDTO pageRequest) {
        final String user = authenticatedUser.getCreator();
        if (user == null) {
            return new ListDTO<>(List.of(), 0L);
        }
        final LocalDateTime now = LocalDateTime.now();
        final int top = pageRequest.getTop() == null
                        ? DEFAULT_RECENT_TOP
                        : pageRequest.getTop().intValue();
        final int skip = pageRequest.getSkip() == null ? 0 : pageRequest.getSkip().intValue();
        final List<Note> notes = repository.findRecent(user, now, top, skip);
        return new ListDTO<>(toSummaries(notes, List.of(), user),
                repository.countRecent(user, now));
    }

    @Override
    public ListDTO<TagDTO> readTags() {
        final List<TagDTO> tags =
                repository.findTags(authenticatedUser.getCreator(), LocalDateTime.now());
        return new ListDTO<>(tags, Long.valueOf(tags.size()));
    }

    @Override
    public ListDTO<NoteSummaryDTO> readBacklinks(final UUID id) throws DataNotFoundException {
        findVisible(id);
        final String user = authenticatedUser.getCreator();
        final List<Note> notes = repository.findBacklinks(id, user, LocalDateTime.now());
        return new ListDTO<>(toSummaries(notes, List.of(), user), Long.valueOf(notes.size()));
    }

    @Override
    public void visit(final UUID id) throws DataNotFoundException {
        findVisible(id);
        final String user = authenticatedUser.getCreator();
        if (user == null) {
            return;
        }
        final NoteVisit visit = repository.findVisit(id, user);
        if (visit != null) {
            visit.setVisited(LocalDateTime.now());
            return;
        }
        final NoteVisit newVisit = new NoteVisit();
        newVisit.setNoteId(id);
        newVisit.setVisited(LocalDateTime.now());
        repository.persist(newVisit);
    }

    @Override
    public ListDTO<NoteVersionSummaryDTO> readVersions(final UUID id)
            throws DataNotFoundException {
        findVisible(id);
        final List<NoteVersionSummaryDTO> versions = repository.findVersions(id)
                .stream()
                .map(mapper::toVersionSummaryDTO)
                .toList();
        return new ListDTO<>(versions, Long.valueOf(versions.size()));
    }

    @Override
    public NoteVersionDTO readVersion(final UUID id, final UUID versionId)
            throws DataNotFoundException {
        findVisible(id);
        return mapper.toVersionDTO(repository.findVersion(id, versionId));
    }

    @Override
    public NoteVersionSummaryDTO createVersion(final UUID id, final CreateNoteVersionDTO payload)
            throws DataNotFoundException {
        final Note entity = findVisible(id);
        final String label = payload == null ? null : payload.getLabel();
        return mapper.toVersionSummaryDTO(
                createSnapshot(entity, NoteVersionKind.MANUAL, label));
    }

    @Override
    public NoteDTO restoreVersion(final UUID id, final UUID versionId)
            throws DataNotFoundException {
        final Note entity = findVisible(id);
        final NoteVersion version = repository.findVersion(id, versionId);

        createSnapshot(entity, NoteVersionKind.AUTO, RESTORE_LABEL);
        entity.setName(version.getName());
        entity.setContent(version.getContent());
        entity.setBody(version.getBody());
        entity.setPlainText(NotePlainText.fromHtml(version.getContent()));
        updateLinks(entity);
        return mapper.toDTO(entity);
    }

    /**
     * Finds a note that is visible to the current user. Standalone notes are private to their
     * creator; notes of other users are reported as not found.
     */
    private Note findVisible(final UUID id) throws DataNotFoundException {
        final Note entity = repository.findById(id);
        final String user = authenticatedUser.getCreator();
        if (entity.getBusinessModule() == null && entity.getCreator() != null && user != null
                && !user.equals(entity.getCreator())) {
            throw new DataNotFoundException(
                    MessageFormat.format("No note with given ID \"{0}\" found", id));
        }
        return entity;
    }

    private NoteVersion createSnapshot(final Note entity, final NoteVersionKind kind,
            final String label) {
        final NoteVersion version = new NoteVersion();
        version.setNoteId(entity.getId());
        version.setKind(kind);
        version.setLabel(label);
        version.setName(entity.getName());
        version.setContent(entity.getContent());
        version.setBody(entity.getBody());
        repository.persist(version);
        if (kind == NoteVersionKind.AUTO) {
            // make sure the new version is taken into account
            repository.flush();
            repository.pruneAutoVersions(entity.getId(), AutoVersionPolicy.MAX_AUTO_VERSIONS);
        }
        return version;
    }

    private void updateLinks(final Note entity) {
        entity.getLinkedNoteIds().clear();
        entity.getLinkedNoteIds().addAll(NoteLinkExtractor.extract(entity.getId(),
                entity.getContent(), entity.getBody()));
    }

    private List<NoteSummaryDTO> toSummaries(final List<Note> notes,
            final List<String> searchWords, final String user) {
        final Map<UUID, LocalDateTime> visits =
                repository.findVisits(user, notes.stream().map(Note::getId).toList());
        return notes.stream()
                .map(note -> {
                    final NoteSummaryDTO dto = mapper.toSummaryDTO(note);
                    final String plainText = note.getPlainText() != null
                                             ? note.getPlainText()
                                             : NotePlainText.fromHtml(note.getContent());
                    dto.setExcerpt(NoteExcerpt.of(plainText, searchWords));
                    dto.setLastVisited(visits.get(note.getId()));
                    return dto;
                })
                .toList();
    }

    /**
     * Checks whether a patch value actually changes the current value; {@code null} means
     * unchanged.
     */
    private static boolean changes(final String newValue, final String currentValue) {
        return newValue != null && !newValue.equals(currentValue);
    }
}
