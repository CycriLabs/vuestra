package com.cycrilabs.vuestra.attachments.core.attachments.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentVersionDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentVersionDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.UpdateAttachmentDTO;
import com.cycrilabs.vuestra.attachments.core.attachments.entity.Attachment;
import com.cycrilabs.vuestra.attachments.core.attachments.entity.AttachmentVersion;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI,
        unmappedSourcePolicy = ReportingPolicy.IGNORE,
        uses = { AttachmentEntityLinkMapper.class })
public interface AttachmentMapper {
    AttachmentDTO toDTO(final Attachment entity);

    AttachmentVersionDTO toDTO(final AttachmentVersion entity);

    /**
     * Describes the content of the version as new content provided by the given user.
     */
    @Mapping(target = "creator", source = "creator")
    @Mapping(target = "mimeType", source = "version.fileType")
    CreateAttachmentVersionDTO toCreateVersionDTO(final AttachmentVersion version,
            final String creator);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "originalName", ignore = true),
            @Mapping(target = "fileType", source = "mimeType"),
            @Mapping(target = "size", ignore = true),
            @Mapping(target = "entityLinks", ignore = true),
            @Mapping(target = "tags", ignore = true),
            @Mapping(target = "version", ignore = true),
            @Mapping(target = "contentCreator", ignore = true),
            @Mapping(target = "contentCreated", ignore = true),
    })
    Attachment fromDTO(final CreateAttachmentDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "originalName", ignore = true),
            @Mapping(target = "fileType", ignore = true),
            @Mapping(target = "size", ignore = true),
            @Mapping(target = "businessModule", ignore = true),
            @Mapping(target = "entityLinks", ignore = true),
            @Mapping(target = "description", ignore = true),
            @Mapping(target = "documentType", ignore = true),
            @Mapping(target = "contentHash", ignore = true),
            @Mapping(target = "tags", ignore = true),
            @Mapping(target = "folderId", ignore = true),
            @Mapping(target = "version", ignore = true),
            @Mapping(target = "contentCreator", ignore = true),
            @Mapping(target = "contentCreated", ignore = true),
    })
    void patchDTO(final UpdateAttachmentDTO dto, @MappingTarget final Attachment entity);
}
