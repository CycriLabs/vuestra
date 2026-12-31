package com.cycrilabs.vuestra.attachments.core.attachments.control;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.InternalServerErrorException;

import lombok.RequiredArgsConstructor;

import org.hibernate.engine.jdbc.proxy.BlobProxy;

import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatisticsDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentVersionDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentsFilterRequestDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentVersionDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.InvalidStatusTransition;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.TagDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.UpdateAttachmentDTO;
import com.cycrilabs.vuestra.attachments.core.attachments.boundary.AttachmentsRepository;
import com.cycrilabs.vuestra.attachments.core.attachments.entity.Attachment;
import com.cycrilabs.vuestra.attachments.core.attachments.entity.AttachmentBinary;
import com.cycrilabs.vuestra.attachments.core.attachments.entity.AttachmentEntityLink;
import com.cycrilabs.vuestra.attachments.core.attachments.entity.AttachmentVersion;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional
@ApplicationScoped
public class AttachmentsServiceImpl implements AttachmentsService {
    private final AuthenticatedUser authenticatedUser;
    private final AttachmentMapper mapper;
    private final AttachmentEntityLinkMapper linkMapper;
    private final AttachmentStatusTransitionValidator transitionValidator;
    private final AttachmentsRepository repository;

    @Override
    public AttachmentDTO saveAttachment(final InputStream inputStream,
            final CreateAttachmentDTO payload) {
        final Attachment attachment = mapper.fromDTO(payload);
        attachment.setCreator(attachment.getCreator() != null
                              ? attachment.getCreator()
                              : authenticatedUser.getCreator());
        // TODO: determine name and size from the upload if not provided by the caller
        attachment.setOriginalName(payload.getOriginalName() != null
                                   ? payload.getOriginalName()
                                   : "which?");
        attachment.setSize(payload.getSize() != null ? payload.getSize().longValue() : 100);
        attachment.setDescription(blankToNull(payload.getDescription()));
        attachment.getTags().addAll(TagNormalizer.normalize(payload.getTags()));
        attachment.setContentCreator(attachment.getCreator());
        attachment.setContentCreated(Instant.now());

        // Handle entity links
        if (payload.getEntityLinks() != null && !payload.getEntityLinks().isEmpty()) {
            // Create entity links from the provided list
            final List<AttachmentEntityLink> entityLinks = payload.getEntityLinks().stream()
                    .map(linkDTO -> {
                        final AttachmentEntityLink link = linkMapper.fromDTO(linkDTO);
                        link.setAttachment(attachment);
                        link.setCreator(authenticatedUser.getCreator());
                        return link;
                    })
                    .toList();
            attachment.getEntityLinks().addAll(entityLinks);
        } else if (payload.getBusinessModule() != null
                && payload.getBusinessType() != null
                && payload.getBusinessIdentifier() != null) {
            // For backward compatibility, create a single link from the legacy fields
            // Only if all required fields are present
            final AttachmentEntityLink link = new AttachmentEntityLink();
            link.setAttachment(attachment);
            link.setBusinessModule(payload.getBusinessModule());
            link.setBusinessType(payload.getBusinessType());
            link.setBusinessIdentifier(payload.getBusinessIdentifier());
            link.setCreator(authenticatedUser.getCreator());
            attachment.getEntityLinks().add(link);
        }

        repository.persist(attachment);

        final AttachmentBinary attachmentBinary = new AttachmentBinary();
        attachmentBinary.setAttachment(attachment);
        attachmentBinary.setBinaryData(BlobProxy.generateProxy(inputStream, Long.MAX_VALUE));
        repository.persist(attachmentBinary);

        return mapper.toDTO(attachment);
    }

    @Override
    public AttachmentDTO loadAttachment(final UUID id) throws DataNotFoundException {
        final Attachment attachment = repository.findById(id);
        if (attachment == null) {
            throw new DataNotFoundException("Attachment not found");
        }
        return mapper.toDTO(attachment);
    }

    @Override
    public boolean isValidStatusTransition(final UUID id, final AttachmentStatus status)
            throws DataNotFoundException {
        return transitionValidator.isValidTransition(findAttachment(id), status);
    }

    @Override
    public void getAttachmentStream(final UUID id, final OutputStream outputStream)
            throws DataNotFoundException {
        final Attachment attachment = repository.findById(id);
        if (attachment == null) {
            throw new DataNotFoundException("Attachment not found");
        }

        try (final BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(
                outputStream);
                final InputStream contentStream = repository.findByAttachment(attachment)
                        .getBinaryData()
                        .getBinaryStream()) {
            contentStream.transferTo(bufferedOutputStream);
        } catch (final Exception e) {
            throw new InternalServerErrorException(e);
        }
    }

    @Override
    public AttachmentDTO updateMetadata(final UUID id, final UpdateAttachmentDTO payload)
            throws DataNotFoundException, InvalidStatusTransition {
        final Attachment attachment = repository.findById(id);
        if (attachment == null) {
            throw new DataNotFoundException("Attachment not found");
        }

        if (payload.getStatus() != null && !transitionValidator.isValidTransition(attachment,
                payload.getStatus())) {
            throw new InvalidStatusTransition(attachment.getId(), attachment.getStatus(),
                    payload.getStatus());
        }

        mapper.patchDTO(payload, attachment);
        if (payload.getDescription() != null) {
            attachment.setDescription(blankToNull(payload.getDescription()));
        }
        if (payload.isClearDocumentType()) {
            attachment.setDocumentType(null);
        } else if (payload.getDocumentType() != null) {
            attachment.setDocumentType(payload.getDocumentType());
        }
        if (payload.isClearFolder()) {
            attachment.setFolderId(null);
        } else if (payload.getFolderId() != null) {
            attachment.setFolderId(payload.getFolderId());
        }
        if (payload.getTags() != null) {
            attachment.getTags().clear();
            attachment.getTags().addAll(TagNormalizer.normalize(payload.getTags()));
        }
        return mapper.toDTO(attachment);
    }

    @Override
    public ListDTO<AttachmentDTO> find(final AttachmentsFilterRequestDTO filter) {
        final List<AttachmentDTO> data = repository.findByFilter(filter)
                .stream()
                .map(mapper::toDTO)
                .toList();
        final Long dataCount = repository.countByFilter(filter);

        return new ListDTO<>(data, dataCount);
    }

    @Override
    public InputStream loadAttachmentBlob(final UUID id) throws DataNotFoundException {
        final Attachment attachment = repository.findById(id);
        if (attachment == null) {
            throw new DataNotFoundException("Attachment not found");
        }

        try {
            return repository.findByAttachment(attachment)
                    .getBinaryData()
                    .getBinaryStream();
        } catch (final Exception e) {
            throw new InternalServerErrorException(e);
        }
    }

    @Override
    public void delete(final UUID id) throws DataNotFoundException {
        final Attachment attachment = repository.findById(id);
        if (attachment == null) {
            throw new DataNotFoundException("Attachment not found");
        }

        attachment.setStatus(AttachmentStatus.DELETED);
    }

    @Override
    public void deletePermanently(final UUID id) throws DataNotFoundException {
        repository.delete(findAttachment(id));
    }

    @Override
    public AttachmentDTO saveVersion(final UUID id, final InputStream content,
            final CreateAttachmentVersionDTO payload) throws DataNotFoundException {
        final Attachment attachment = findAttachment(id);

        repository.createVersionFromContent(attachment);
        repository.findByAttachment(attachment)
                .setBinaryData(BlobProxy.generateProxy(content, payload.getSize()));

        attachment.setVersion(attachment.getVersion() + 1);
        attachment.setOriginalName(payload.getOriginalName());
        attachment.setFileType(payload.getMimeType());
        attachment.setSize(payload.getSize());
        attachment.setContentHash(payload.getContentHash());
        attachment.setContentCreator(payload.getCreator() != null
                                     ? payload.getCreator()
                                     : authenticatedUser.getCreator());
        attachment.setContentCreated(Instant.now());
        return mapper.toDTO(attachment);
    }

    @Override
    public AttachmentDTO restoreVersion(final UUID id, final int version, final String creator)
            throws DataNotFoundException {
        final AttachmentVersion restoredVersion = findVersion(id, version);
        try (final InputStream content = restoredVersion.getBinaryData().getBinaryStream()) {
            final AttachmentDTO attachment = saveVersion(id, content,
                    mapper.toCreateVersionDTO(restoredVersion, creator));
            // the content is copied on flush, which has to happen before the stream is closed
            repository.flush();
            return attachment;
        } catch (final IOException | SQLException e) {
            throw new InternalServerErrorException(e);
        }
    }

    @Override
    public List<AttachmentVersionDTO> readVersions(final UUID id) throws DataNotFoundException {
        return repository.findVersions(findAttachment(id))
                .stream()
                .map(mapper::toDTO)
                .toList();
    }

    @Override
    public AttachmentVersionDTO loadVersion(final UUID id, final int version)
            throws DataNotFoundException {
        return mapper.toDTO(findVersion(id, version));
    }

    @Override
    public void getVersionStream(final UUID id, final int version,
            final OutputStream outputStream) throws DataNotFoundException {
        final AttachmentVersion attachmentVersion = findVersion(id, version);
        try (final BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(
                outputStream);
                final InputStream contentStream = attachmentVersion.getBinaryData()
                        .getBinaryStream()) {
            contentStream.transferTo(bufferedOutputStream);
        } catch (final Exception e) {
            throw new InternalServerErrorException(e);
        }
    }

    @Override
    public List<TagDTO> readTags(final String businessModule) {
        return repository.findTags(businessModule);
    }

    @Override
    public AttachmentStatisticsDTO readStatistics(final String businessModule) {
        return AttachmentStatistics.of(repository.findStatisticGroups(businessModule));
    }

    private Attachment findAttachment(final UUID id) throws DataNotFoundException {
        final Attachment attachment = repository.findById(id);
        if (attachment == null) {
            throw new DataNotFoundException("Attachment not found");
        }
        return attachment;
    }

    private AttachmentVersion findVersion(final UUID id, final int version)
            throws DataNotFoundException {
        return repository.findVersion(findAttachment(id), version)
                .orElseThrow(() -> new DataNotFoundException("Attachment version not found"));
    }

    private static String blankToNull(final String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
