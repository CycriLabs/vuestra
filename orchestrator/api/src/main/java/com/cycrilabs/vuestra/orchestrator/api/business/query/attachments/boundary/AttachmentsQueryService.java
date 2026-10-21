package com.cycrilabs.vuestra.orchestrator.api.business.query.attachments.boundary;

import java.io.OutputStream;
import java.util.UUID;
import jakarta.validation.Valid;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentsFilterRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface AttachmentsQueryService {
    ListDTO<AttachmentDTO> readAll(@Valid final AttachmentsFilterRequestDTO filter);

    AttachmentDTO download(final UUID id) throws DataNotFoundException;

    void writeAttachment(final UUID id, final OutputStream outputStream)
            throws DataNotFoundException;
}
