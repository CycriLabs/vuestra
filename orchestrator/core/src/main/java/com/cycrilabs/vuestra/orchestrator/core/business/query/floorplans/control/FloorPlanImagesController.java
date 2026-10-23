package com.cycrilabs.vuestra.orchestrator.core.business.query.floorplans.control;

import java.io.OutputStream;
import java.text.MessageFormat;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentEntityLinkDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.entity.FloorPlanImageDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessModule;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Reads floor plan background images, i.e. attachments linked as
 * {@code PERSONS/FLOOR_PLAN/<floorPlanId>}.
 */
@RequiredArgsConstructor
@RequestScoped
public class FloorPlanImagesController {
    public static final String BUSINESS_TYPE = "FLOOR_PLAN";

    private final AttachmentsService attachmentsService;

    /**
     * The image, if it is linked to the floor plan and not deleted.
     */
    public FloorPlanImageDTO read(final UUID floorPlanId, final UUID imageId)
            throws DataNotFoundException {
        final AttachmentDTO attachment;
        try {
            attachment = attachmentsService.loadAttachment(imageId);
        } catch (final DataNotFoundException e) {
            throw notFound(imageId);
        }
        final boolean linked = attachment.getEntityLinks().stream()
                .anyMatch(link -> isLinkTo(link, floorPlanId));
        if (!linked || attachment.getStatus() == AttachmentStatus.DELETED) {
            throw notFound(imageId);
        }
        return toImage(attachment);
    }

    public void write(final UUID imageId, final OutputStream outputStream)
            throws DataNotFoundException {
        attachmentsService.getAttachmentStream(imageId, outputStream);
    }

    public static FloorPlanImageDTO toImage(final AttachmentDTO attachment) {
        return new FloorPlanImageDTO(attachment.getId(), FloorPlanImageDTO.ref(attachment.getId()),
                attachment.getOriginalName() != null
                ? attachment.getOriginalName()
                : attachment.getDisplayName(),
                attachment.getFileType(), attachment.getSize());
    }

    private static boolean isLinkTo(final AttachmentEntityLinkDTO link, final UUID floorPlanId) {
        return BusinessModule.PERSONS.name().equals(link.getBusinessModule())
                && BUSINESS_TYPE.equals(link.getBusinessType())
                && floorPlanId.toString().equals(link.getBusinessIdentifier());
    }

    private static DataNotFoundException notFound(final UUID imageId) {
        return new DataNotFoundException(MessageFormat.format(
                "No floor plan image with given ID \"{0}\" found", imageId));
    }
}
