package com.cycrilabs.vuestra.orchestrator.api.business.query.documents.boundary;

import java.io.OutputStream;
import java.util.UUID;

import jakarta.validation.Valid;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatisticsDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentsFilterRequestDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.TagDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface DocumentsQueryService {
    /**
     * Lists the documents matching the filter. Deleted documents are only returned if the filter
     * asks for status {@code DELETED}.
     */
    ListDTO<AttachmentDTO> readAll(@Valid final AttachmentsFilterRequestDTO filter);

    /**
     * @throws DataNotFoundException if there is no document with the given ID
     */
    AttachmentDTO read(final UUID id) throws DataNotFoundException;

    void writeContent(final UUID id, final OutputStream outputStream)
            throws DataNotFoundException;

    ListDTO<TagDTO> readTags();

    AttachmentStatisticsDTO readStatistics();
}
