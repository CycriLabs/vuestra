package com.cycrilabs.vuestra.orchestrator.web.business.query.attachments.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.StreamingOutput;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentsFilterRequestDTO;
import com.cycrilabs.vuestra.attachments.client.rest.attachments.entity.AttachmentsFilterParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.orchestrator.api.business.query.attachments.boundary.AttachmentsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.attachments.boundary.AttachmentsQueryResource;
import com.cycrilabs.vuestra.orchestrator.web.infrastructure.ContentDispositions;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class AttachmentsQueryResourceImpl implements AttachmentsQueryResource {
    private final AttachmentsQueryService service;

    @Override
    public ListDTO<AttachmentDTO> readAll(final AttachmentsFilterParamDTO filter) {
        return service.readAll(ListRequestParamMapper.apply(AttachmentsFilterRequestDTO.builder(),
                        filter)
                .businessModule(filter.getBusinessModule())
                .businessType(filter.getBusinessType())
                .businessIdentifier(filter.getBusinessIdentifier())
                .status(filter.getStatus())
                .excludeDeleted(filter.isExcludeDeleted())
                .build());
    }

    @Override
    public Response download(final UUID id) {
        final AttachmentDTO attachment;
        try {
            attachment = service.download(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }

        final StreamingOutput streamingOutput = outputStream -> {
            try {
                service.writeAttachment(id, outputStream);
            } catch (final DataNotFoundException e) {
                throw new NotFoundException(e);
            }
        };
        final String mimeType =
                attachment.getFileType() == null || attachment.getFileType().isBlank()
                ? MediaType.APPLICATION_OCTET_STREAM
                : attachment.getFileType();
        return Response.ok(streamingOutput, mimeType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDispositions.inline(attachment.getOriginalName()))
                .build();
    }
}
