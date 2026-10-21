package com.cycrilabs.vuestra.orchestrator.core.business.query.attachments.boundary;

import java.io.OutputStream;
import java.util.UUID;
import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentsFilterRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.attachments.boundary.AttachmentsQueryService;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RequestScoped
public class AttachmentsQueryServiceImpl implements AttachmentsQueryService {
    private final AttachmentsService service;

    @Override
    public ListDTO<AttachmentDTO> readAll(final AttachmentsFilterRequestDTO filter) {
        return service.find(filter);
    }

    @Override
    public AttachmentDTO download(final UUID id) throws DataNotFoundException {
        return service.loadAttachment(id);
    }

    @Override
    public void writeAttachment(final UUID id, final OutputStream outputStream)
            throws DataNotFoundException {
        service.getAttachmentStream(id, outputStream);
    }
}
