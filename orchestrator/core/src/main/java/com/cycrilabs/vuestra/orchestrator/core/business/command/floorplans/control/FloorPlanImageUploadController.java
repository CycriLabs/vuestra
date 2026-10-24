package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.NotSupportedException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.entity.FloorPlanImageDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.entity.UploadFloorPlanImageDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessModule;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.UploadedFile;
import com.cycrilabs.vuestra.orchestrator.core.business.command.shared.control.AttachmentUploadController;
import com.cycrilabs.vuestra.orchestrator.core.business.query.floorplans.control.FloorPlanImagesController;

/**
 * Stores floor plan background images as attachments linked as
 * {@code PERSONS/FLOOR_PLAN/<floorPlanId>}.
 */
@RequiredArgsConstructor
@RequestScoped
public class FloorPlanImageUploadController {
    private final AttachmentUploadController attachmentUploadController;

    public FloorPlanImageDTO upload(final UUID floorPlanId,
            final UploadFloorPlanImageDTO requestPayload, final UploadedFile file) {
        if (file == null) {
            throw new BadRequestException("A file is required");
        }
        if (file.size() > FloorPlanImageDTO.MAX_SIZE) {
            throw new ClientErrorException("The image exceeds the maximum size of 10 MB",
                    Response.Status.REQUEST_ENTITY_TOO_LARGE);
        }
        final String mimeType = FloorPlanImageTypes.detect(readHeader(file))
                .orElseThrow(() -> new NotSupportedException(
                        "Only PNG, JPEG and WebP images are supported"));

        final CreateAttachmentDTO metaData = new CreateAttachmentDTO();
        metaData.setBusinessModule(BusinessModule.PERSONS.name());
        metaData.setBusinessType(FloorPlanImagesController.BUSINESS_TYPE);
        metaData.setBusinessIdentifier(floorPlanId.toString());
        metaData.setStatus(AttachmentStatus.PUBLISHED);
        if (requestPayload != null) {
            metaData.setDisplayName(requestPayload.getDisplayName());
        }

        // the detected type replaces the content type sent by the client
        final AttachmentDTO attachment = attachmentUploadController.save(
                new UploadedFile(file.path(), file.fileName(), mimeType, file.size()), metaData);
        return FloorPlanImagesController.toImage(attachment);
    }

    private static byte[] readHeader(final UploadedFile file) {
        try (InputStream content = file.open()) {
            return content.readNBytes(FloorPlanImageTypes.HEADER_LENGTH);
        } catch (final IOException e) {
            throw new InternalServerErrorException(e);
        }
    }
}
