package com.cycrilabs.vuestra.orchestrator.web.business.query.documents.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.StreamingOutput;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatisticsDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentVersionDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentsFilterRequestDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.TagDTO;
import com.cycrilabs.vuestra.attachments.api.folders.entity.DocumentFolderDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.orchestrator.api.business.query.documents.boundary.DocumentsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.documents.boundary.DocumentsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.documents.entity.DocumentsFilterParamDTO;
import com.cycrilabs.vuestra.orchestrator.web.infrastructure.ContentDispositions;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class DocumentsQueryResourceImpl implements DocumentsQueryResource {
    private final DocumentsQueryService service;

    @Override
    public ListDTO<AttachmentDTO> readAll(final DocumentsFilterParamDTO filter) {
        return service.readAll(ListRequestParamMapper.apply(AttachmentsFilterRequestDTO.builder(),
                        filter)
                .search(filter.getSearch())
                .documentType(filter.getDocumentType())
                .tag(filter.getTag())
                .folderId(filter.getFolderId())
                .unfiled(filter.isUnfiled())
                .unclassified(filter.isUnclassified())
                .status(filter.getStatus())
                .fileType(filter.getFileType())
                .contentHash(filter.getContentHash())
                .build());
    }

    @Override
    public ListDTO<DocumentFolderDTO> readFolders() {
        return service.readFolders();
    }

    @Override
    public ListDTO<TagDTO> readTags() {
        return service.readTags();
    }

    @Override
    public AttachmentStatisticsDTO readStatistics() {
        return service.readStatistics();
    }

    @Override
    public AttachmentDTO read(final UUID id) {
        try {
            return service.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public Response download(final UUID id) {
        final AttachmentDTO document = read(id);
        final StreamingOutput streamingOutput = outputStream -> {
            try {
                service.writeContent(id, outputStream);
            } catch (final DataNotFoundException e) {
                throw new NotFoundException(e);
            }
        };
        return Response.ok(streamingOutput, mimeType(document.getFileType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDispositions.inline(document.getOriginalName()))
                .build();
    }

    @Override
    public ListDTO<AttachmentVersionDTO> readVersions(final UUID id) {
        try {
            return service.readVersions(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public Response downloadVersion(final UUID id, final int version) {
        final AttachmentVersionDTO documentVersion;
        try {
            documentVersion = service.readVersion(id, version);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
        final StreamingOutput streamingOutput = outputStream -> {
            try {
                service.writeVersionContent(id, version, outputStream);
            } catch (final DataNotFoundException e) {
                throw new NotFoundException(e);
            }
        };
        return Response.ok(streamingOutput, mimeType(documentVersion.getFileType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDispositions.inline(documentVersion.getOriginalName()))
                .build();
    }

    private static String mimeType(final String fileType) {
        return fileType == null || fileType.isBlank()
               ? MediaType.APPLICATION_OCTET_STREAM
               : fileType;
    }
}
