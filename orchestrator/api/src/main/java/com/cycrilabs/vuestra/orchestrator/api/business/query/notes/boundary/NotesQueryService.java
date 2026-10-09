package com.cycrilabs.vuestra.orchestrator.api.business.query.notes.boundary;

import java.io.OutputStream;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteSummaryDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteVersionDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteVersionSummaryDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NotesFilterRequestDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.TagDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.notes.entity.NoteAssetDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface NotesQueryService {
    NoteDTO read(@NotNull final UUID id) throws DataNotFoundException;

    ListDTO<NoteDTO> read(final PageRequestDTO pageRequest);

    ListDTO<NoteDTO> readForBusinessEntity(final String businessModule, final String businessType,
            final String businessIdentifier, final PageRequestDTO pageRequest);

    ListDTO<NoteSummaryDTO> readSummaries(final NotesFilterRequestDTO filter);

    ListDTO<NoteSummaryDTO> readRecent(final PageRequestDTO pageRequest);

    ListDTO<TagDTO> readTags();

    ListDTO<NoteSummaryDTO> readBacklinks(@NotNull final UUID id) throws DataNotFoundException;

    ListDTO<NoteVersionSummaryDTO> readVersions(@NotNull final UUID id)
            throws DataNotFoundException;

    NoteVersionDTO readVersion(@NotNull final UUID id, @NotNull final UUID versionId)
            throws DataNotFoundException;

    ListDTO<NoteAssetDTO> readAssets(@NotNull final UUID id) throws DataNotFoundException;

    /**
     * Reads the metadata of an asset. Fails if the asset does not belong to a note that is
     * visible to the current user. Must be called before {@link #writeAsset(UUID, OutputStream)}.
     */
    NoteAssetDTO readAsset(@NotNull final UUID assetId) throws DataNotFoundException;

    /**
     * Writes the binary content of an asset to the given stream.
     */
    void writeAsset(@NotNull final UUID assetId, final OutputStream outputStream)
            throws DataNotFoundException;
}
