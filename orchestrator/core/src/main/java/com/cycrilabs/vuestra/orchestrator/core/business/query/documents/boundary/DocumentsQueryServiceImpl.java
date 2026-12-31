package com.cycrilabs.vuestra.orchestrator.core.business.query.documents.boundary;

import java.io.OutputStream;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatisticsDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentVersionDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentsFilterRequestDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.TagDTO;
import com.cycrilabs.vuestra.attachments.api.folders.boundary.DocumentFoldersService;
import com.cycrilabs.vuestra.attachments.api.folders.entity.DocumentFolderDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity.DocumentConstants;
import com.cycrilabs.vuestra.orchestrator.api.business.query.documents.boundary.DocumentsQueryService;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessModule;
import com.cycrilabs.vuestra.orchestrator.core.business.query.documents.control.DocumentsFilter;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class DocumentsQueryServiceImpl implements DocumentsQueryService {
    private final AttachmentsService attachmentsService;
    private final DocumentFoldersService foldersService;

    @Override
    public ListDTO<AttachmentDTO> readAll(final AttachmentsFilterRequestDTO filter) {
        filter.setExcludeDeleted(filter.getStatus() != AttachmentStatus.DELETED);
        return attachmentsService.find(DocumentsFilter.limitToDocuments(filter));
    }

    @Override
    public AttachmentDTO read(final UUID id) throws DataNotFoundException {
        final AttachmentDTO attachment = attachmentsService.loadAttachment(id);
        if (!DocumentConstants.isDocument(attachment)) {
            throw new DataNotFoundException("Document not found");
        }
        return attachment;
    }

    @Override
    public void writeContent(final UUID id, final OutputStream outputStream)
            throws DataNotFoundException {
        read(id);
        attachmentsService.getAttachmentStream(id, outputStream);
    }

    @Override
    public ListDTO<AttachmentVersionDTO> readVersions(final UUID id)
            throws DataNotFoundException {
        read(id);
        final List<AttachmentVersionDTO> versions = attachmentsService.readVersions(id);
        return new ListDTO<>(versions, Long.valueOf(versions.size()));
    }

    @Override
    public AttachmentVersionDTO readVersion(final UUID id, final int version)
            throws DataNotFoundException {
        read(id);
        return attachmentsService.loadVersion(id, version);
    }

    @Override
    public void writeVersionContent(final UUID id, final int version,
            final OutputStream outputStream) throws DataNotFoundException {
        read(id);
        attachmentsService.getVersionStream(id, version, outputStream);
    }

    @Override
    public ListDTO<DocumentFolderDTO> readFolders() {
        return foldersService.readAll();
    }

    @Override
    public ListDTO<TagDTO> readTags() {
        final List<TagDTO> tags = attachmentsService.readTags(BusinessModule.DOCUMENTS.name());
        return new ListDTO<>(tags, Long.valueOf(tags.size()));
    }

    @Override
    public AttachmentStatisticsDTO readStatistics() {
        return attachmentsService.readStatistics(BusinessModule.DOCUMENTS.name());
    }
}
