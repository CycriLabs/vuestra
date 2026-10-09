package com.cycrilabs.vuestra.orchestrator.web.business.query.notes.boundary;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.StreamingOutput;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteSummaryDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteVersionDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteVersionSummaryDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NotesFilterRequestDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.TagDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.notes.boundary.NotesQueryService;
import com.cycrilabs.vuestra.orchestrator.api.business.query.notes.entity.NoteAssetDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.notes.boundary.NotesQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.notes.entity.NotesFilterParamDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.notes.entity.RecentNotesParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class NotesQueryResourceImpl implements NotesQueryResource {
    private final NotesQueryService service;

    @Override
    public NoteDTO read(final UUID id) {
        try {
            return service.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public ListDTO<NoteDTO> read(final ListRequestParamDTO listRequestParam) {
        return service.read(ListRequestParamMapper.toPageRequest(listRequestParam));
    }

    @Override
    public ListDTO<NoteDTO> readForBusinessEntity(final String businessModule,
            final String businessType, final String businessIdentifier,
            final ListRequestParamDTO listRequestParam) {
        return service.readForBusinessEntity(businessModule, businessType, businessIdentifier,
                ListRequestParamMapper.toPageRequest(listRequestParam));
    }

    @Override
    public ListDTO<NoteSummaryDTO> readSummaries(final NotesFilterParamDTO filter) {
        return service.readSummaries(
                ListRequestParamMapper.apply(NotesFilterRequestDTO.builder(), filter)
                        .search(filter.getSearch())
                        .notebookId(filter.getNotebookId())
                        .inbox(filter.getInbox())
                        .tag(filter.getTag())
                        .type(filter.getType())
                        .pinned(filter.getPinned())
                        .status(filter.getStatus())
                        .scratch(filter.getScratch())
                        .standalone(filter.getStandalone())
                        .build());
    }

    @Override
    public ListDTO<NoteSummaryDTO> readRecent(final RecentNotesParamDTO params) {
        return service.readRecent(PageRequestDTO.builder()
                .top(params.getTop())
                .skip(params.getSkip())
                .build());
    }

    @Override
    public ListDTO<TagDTO> readTags() {
        return service.readTags();
    }

    @Override
    public ListDTO<NoteSummaryDTO> readBacklinks(final UUID id) {
        try {
            return service.readBacklinks(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public ListDTO<NoteVersionSummaryDTO> readVersions(final UUID id) {
        try {
            return service.readVersions(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public NoteVersionDTO readVersion(final UUID id, final UUID versionId) {
        try {
            return service.readVersion(id, versionId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public ListDTO<NoteAssetDTO> readAssets(final UUID id) {
        try {
            return service.readAssets(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public Response downloadAsset(final UUID assetId) {
        final NoteAssetDTO asset;
        try {
            asset = service.readAsset(assetId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }

        final StreamingOutput streamingOutput = outputStream -> {
            try {
                service.writeAsset(assetId, outputStream);
            } catch (final DataNotFoundException e) {
                throw new NotFoundException(e);
            }
        };
        final String mimeType = asset.getMimeType() == null || asset.getMimeType().isBlank()
                                ? MediaType.APPLICATION_OCTET_STREAM
                                : asset.getMimeType();
        return Response.ok(streamingOutput, mimeType)
                .header(HttpHeaders.CONTENT_DISPOSITION, createContentDisposition(asset))
                .build();
    }

    /**
     * Creates an inline content disposition with an ASCII fallback file name and the UTF-8 file
     * name according to RFC 6266.
     */
    private static String createContentDisposition(final NoteAssetDTO asset) {
        final String fileName = asset.getFileName() == null ? "file" : asset.getFileName();
        final String fallback = fileName.replaceAll("[^\\x20-\\x7E]", "_")
                .replace("\\", "_")
                .replace("\"", "_");
        final String encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8)
                .replace("+", "%20");
        return "inline; filename=\"" + fallback + "\"; filename*=UTF-8''" + encoded;
    }
}
