package com.cycrilabs.vuestra.orchestrator.core.business.query.notes.boundary;

import java.io.OutputStream;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.notes.api.notes.boundary.NotesService;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteSummaryDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteVersionDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteVersionSummaryDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NotesFilterRequestDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.TagDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.notes.boundary.NotesQueryService;
import com.cycrilabs.vuestra.orchestrator.api.business.query.notes.entity.NoteAssetDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.query.notes.control.NoteAssetsController;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class NotesQueryServiceImpl implements NotesQueryService {
    private final NotesService notesService;
    private final NoteAssetsController assetsController;

    @Override
    public NoteDTO read(final UUID id) throws DataNotFoundException {
        return notesService.read(id);
    }

    @Override
    public ListDTO<NoteDTO> read(final PageRequestDTO pageRequest) {
        return notesService.readAll(pageRequest);
    }

    @Override
    public ListDTO<NoteDTO> readForBusinessEntity(final String businessModule,
            final String businessType, final String businessIdentifier,
            final PageRequestDTO pageRequest) {
        return notesService.readNotesForBusinessEntity(businessModule, businessType,
                businessIdentifier, pageRequest);
    }

    @Override
    public ListDTO<NoteSummaryDTO> readSummaries(final NotesFilterRequestDTO filter) {
        return notesService.readSummaries(filter);
    }

    @Override
    public ListDTO<NoteSummaryDTO> readRecent(final PageRequestDTO pageRequest) {
        return notesService.readRecent(pageRequest);
    }

    @Override
    public ListDTO<TagDTO> readTags() {
        return notesService.readTags();
    }

    @Override
    public ListDTO<NoteSummaryDTO> readBacklinks(final UUID id) throws DataNotFoundException {
        return notesService.readBacklinks(id);
    }

    @Override
    public ListDTO<NoteVersionSummaryDTO> readVersions(final UUID id)
            throws DataNotFoundException {
        return notesService.readVersions(id);
    }

    @Override
    public NoteVersionDTO readVersion(final UUID id, final UUID versionId)
            throws DataNotFoundException {
        return notesService.readVersion(id, versionId);
    }

    @Override
    public ListDTO<NoteAssetDTO> readAssets(final UUID id) throws DataNotFoundException {
        return assetsController.readAll(id);
    }

    @Override
    public NoteAssetDTO readAsset(final UUID assetId) throws DataNotFoundException {
        return assetsController.read(assetId);
    }

    @Override
    public void writeAsset(final UUID assetId, final OutputStream outputStream)
            throws DataNotFoundException {
        assetsController.write(assetId, outputStream);
    }
}
