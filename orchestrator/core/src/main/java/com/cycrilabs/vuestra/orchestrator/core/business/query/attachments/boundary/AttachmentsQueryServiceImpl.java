package com.cycrilabs.vuestra.orchestrator.core.business.query.attachments.boundary;

import java.io.OutputStream;
import java.util.UUID;
import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentsFilterRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.attachments.boundary.AttachmentsQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control.DocumentLookup;
import com.cycrilabs.vuestra.orchestrator.core.business.query.documents.control.DocumentsFilter;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import lombok.RequiredArgsConstructor;

/**
 * Reads documents only. The files of all other modules are read through the endpoints of their
 * module.
 */
@RequiredArgsConstructor
@RequestScoped
public class AttachmentsQueryServiceImpl implements AttachmentsQueryService {
    private final AttachmentsService service;
    private final DocumentLookup documentLookup;

    @Override
    public ListDTO<AttachmentDTO> readAll(final AttachmentsFilterRequestDTO filter) {
        return service.find(DocumentsFilter.limitToDocuments(filter));
    }

    @Override
    public AttachmentDTO download(final UUID id) throws DataNotFoundException {
        return documentLookup.find(id)
                .orElseThrow(() -> new DataNotFoundException("Attachment not found"));
    }

    @Override
    public void writeAttachment(final UUID id, final OutputStream outputStream)
            throws DataNotFoundException {
        download(id);
        service.getAttachmentStream(id, outputStream);
    }
}
