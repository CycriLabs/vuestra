package com.cycrilabs.vuestra.attachments.web.attachments.boundary;

import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.StreamingOutput;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentsFilterRequestDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.InvalidStatusTransition;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.UpdateAttachmentDTO;
import com.cycrilabs.vuestra.attachments.client.rest.attachments.boundary.AttachmentsResource;
import com.cycrilabs.vuestra.attachments.client.rest.attachments.entity.AttachmentsFilterParamDTO;
import com.cycrilabs.vuestra.attachments.client.rest.attachments.entity.CreateAttachmentMultipartFormDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class AttachmentsResourceImpl implements AttachmentsResource {
    private final Validator validator;
    private final AttachmentsService controller;

    @Override
    public ListDTO<AttachmentDTO> readAll(final AttachmentsFilterParamDTO filter) {
        return controller.find(
                ListRequestParamMapper.apply(AttachmentsFilterRequestDTO.builder(), filter)
                        .businessModule(filter.getBusinessModule())
                        .businessType(filter.getBusinessType())
                        .businessIdentifier(filter.getBusinessIdentifier())
                        .status(filter.getStatus())
                        .excludeDeleted(filter.isExcludeDeleted())
                        .search(filter.getSearch())
                        .documentType(filter.getDocumentType())
                        .tag(filter.getTag())
                        .fileType(filter.getFileType())
                        .contentHash(filter.getContentHash())
                        .folderId(filter.getFolderId())
                        .unfiled(filter.isUnfiled())
                        .unclassified(filter.isUnclassified())
                        .build());
    }

    @Override
    public AttachmentDTO upload(final CreateAttachmentMultipartFormDTO payload) {
        final Set<ConstraintViolation<CreateAttachmentDTO>> constraintViolations =
                validator.validate(payload.getPayload());
        if (!constraintViolations.isEmpty()) {
            throw new ConstraintViolationException(constraintViolations);
        }

        return controller.saveAttachment(payload.getAttachment(), payload.getPayload());
    }

    @Override
    public Response download(@PathParam("id") final UUID id) {
        try {
            final AttachmentDTO attachment = controller.loadAttachment(id);
            final StreamingOutput streamingOutput =
                    outputStream -> {
                        try {
                            controller.getAttachmentStream(id, outputStream);
                        } catch (final DataNotFoundException e) {
                            throw new NotFoundException(e);
                        }
                    };

            return Response.ok(streamingOutput)
                    .header("Content-Disposition",
                            "inline; filename=\"" + attachment.getOriginalName() + "\"")
                    .build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public AttachmentDTO updateMetadata(final UUID id, final UpdateAttachmentDTO payload) {
        try {
            return controller.updateMetadata(id, payload);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        } catch (final InvalidStatusTransition e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public Response delete(final UUID id) {
        try {
            controller.delete(id);
            return Response.noContent()
                    .build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
