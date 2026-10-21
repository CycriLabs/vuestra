package com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.MessageFormat;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentsFilterRequestDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.entity.ProjectAttachmentDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessModule;
import com.cycrilabs.vuestra.orchestrator.core.business.command.notes.control.NoteAssetUploadController;
import com.cycrilabs.vuestra.projects.api.issues.boundary.ProjectIssuesService;
import com.cycrilabs.vuestra.projects.api.projects.boundary.ProjectsService;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Attachments of projects and issues are linked to {@code PROJECTS/PROJECT/<project id>} and
 * {@code PROJECTS/ISSUE/<issue id>}; ids are used instead of slug or business id, so renames do
 * not orphan attachments. Every operation checks that the owning project or issue exists and is
 * not deleted; there is no project role model, so this plus authentication is the authorization.
 */
@RequiredArgsConstructor
@RequestScoped
public class ProjectAttachmentsController {
    public static final String BUSINESS_TYPE_PROJECT = "PROJECT";
    public static final String BUSINESS_TYPE_ISSUE = "ISSUE";
    private static final int MAX_ATTACHMENTS = 1000;

    private final AttachmentsService attachmentsService;
    private final ProjectsService projectsService;
    private final ProjectIssuesService projectIssuesService;

    public ListDTO<ProjectAttachmentDTO> list(final ProjectAttachmentOwner owner)
            throws DataNotFoundException {
        final Link link = resolve(owner);
        // an empty sort lists the newest attachments first
        final AttachmentsFilterRequestDTO filter = AttachmentsFilterRequestDTO.builder()
                .top(Integer.valueOf(MAX_ATTACHMENTS))
                .skip(Integer.valueOf(0))
                .sort(List.of())
                .businessModule(BusinessModule.PROJECTS.name())
                .businessType(link.businessType())
                .businessIdentifier(link.businessIdentifier())
                .excludeDeleted(true)
                .build();
        final ListDTO<AttachmentDTO> attachments = attachmentsService.find(filter);
        final List<ProjectAttachmentDTO> data = attachments.getData()
                .stream()
                .map(ProjectAttachmentsController::toDTO)
                .toList();
        return new ListDTO<>(data, attachments.getMeta().getTotalCount());
    }

    public ProjectAttachmentDTO upload(final ProjectAttachmentOwner owner, final InputStream file,
            final ProjectAttachmentMetaData metaData) throws DataNotFoundException {
        if (metaData == null || isBlank(metaData.originalName())
                || isBlank(metaData.mimeType()) || file == null) {
            throw new BadRequestException("File, file name and MIME type are required");
        }
        final Link link = resolve(owner);

        // the file is read into memory to determine its size
        final byte[] content = readLimited(file);

        final CreateAttachmentDTO payload = new CreateAttachmentDTO();
        payload.setBusinessModule(BusinessModule.PROJECTS.name());
        payload.setBusinessType(link.businessType());
        payload.setBusinessIdentifier(link.businessIdentifier());
        payload.setStatus(AttachmentStatus.PUBLISHED);
        payload.setDisplayName(isBlank(metaData.displayName())
                               ? metaData.originalName()
                               : metaData.displayName());
        payload.setOriginalName(metaData.originalName());
        payload.setMimeType(metaData.mimeType());
        payload.setSize(Long.valueOf(content.length));

        return toDTO(attachmentsService.saveAttachment(new ByteArrayInputStream(content), payload));
    }

    public ProjectAttachmentDTO read(final ProjectAttachmentOwner owner, final UUID attachmentId)
            throws DataNotFoundException {
        return toDTO(load(owner, attachmentId));
    }

    public void stream(final ProjectAttachmentOwner owner, final UUID attachmentId,
            final OutputStream outputStream) throws DataNotFoundException {
        load(owner, attachmentId);
        attachmentsService.getAttachmentStream(attachmentId, outputStream);
    }

    public void delete(final ProjectAttachmentOwner owner, final UUID attachmentId)
            throws DataNotFoundException {
        load(owner, attachmentId);
        attachmentsService.delete(attachmentId);
    }

    public static ProjectAttachmentDTO toDTO(final AttachmentDTO attachment) {
        final ProjectAttachmentDTO dto = new ProjectAttachmentDTO();
        dto.setId(attachment.getId());
        dto.setDisplayName(attachment.getDisplayName());
        dto.setOriginalName(attachment.getOriginalName());
        dto.setMimeType(attachment.getFileType());
        dto.setSize(attachment.getSize());
        dto.setCreator(attachment.getCreator());
        dto.setCreated(attachment.getCreated());
        return dto;
    }

    /**
     * Loads the attachment if the owner is accessible and the attachment is linked to it and not
     * deleted, so attachments cannot be reached through another project or issue.
     */
    private AttachmentDTO load(final ProjectAttachmentOwner owner, final UUID attachmentId)
            throws DataNotFoundException {
        final Link link = resolve(owner);
        final AttachmentDTO attachment = attachmentsService.loadAttachment(attachmentId);
        final boolean linked = attachment.getEntityLinks()
                .stream()
                .anyMatch(entityLink ->
                        BusinessModule.PROJECTS.name().equals(entityLink.getBusinessModule())
                                && link.businessType().equals(entityLink.getBusinessType())
                                && link.businessIdentifier()
                                .equals(entityLink.getBusinessIdentifier()));
        if (!linked || attachment.getStatus() == AttachmentStatus.DELETED) {
            throw new DataNotFoundException(MessageFormat.format(
                    "No attachment with given ID \"{0}\" found", attachmentId));
        }
        return attachment;
    }

    /**
     * Ensures that the project or issue exists and is not deleted and returns its link.
     */
    private Link resolve(final ProjectAttachmentOwner owner) throws DataNotFoundException {
        if (owner.isIssue()) {
            final UUID issueId =
                    projectIssuesService.read(owner.projectSlug(), owner.issueBusinessId())
                            .getId();
            return new Link(BUSINESS_TYPE_ISSUE, issueId.toString());
        }
        final UUID projectId = projectsService.read(owner.projectSlug()).getId();
        return new Link(BUSINESS_TYPE_PROJECT, projectId.toString());
    }

    private static byte[] readLimited(final InputStream file) {
        try (file) {
            final byte[] content = file.readNBytes(NoteAssetUploadController.MAX_SIZE + 1);
            if (content.length > NoteAssetUploadController.MAX_SIZE) {
                throw new ClientErrorException("The file exceeds the maximum size of 100 MB",
                        Response.Status.REQUEST_ENTITY_TOO_LARGE);
            }
            return content;
        } catch (final IOException e) {
            throw new InternalServerErrorException(e);
        }
    }

    private static boolean isBlank(final String value) {
        return value == null || value.isBlank();
    }

    private record Link(String businessType, String businessIdentifier) {
    }
}
