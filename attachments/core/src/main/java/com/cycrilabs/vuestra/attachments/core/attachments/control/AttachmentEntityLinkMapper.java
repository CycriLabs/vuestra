package com.cycrilabs.vuestra.attachments.core.attachments.control;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Mappings;
import org.mapstruct.ReportingPolicy;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentEntityLinkDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentEntityLinkDTO;
import com.cycrilabs.vuestra.attachments.core.attachments.entity.AttachmentEntityLink;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface AttachmentEntityLinkMapper {
    AttachmentEntityLinkDTO toDTO(final AttachmentEntityLink entity);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "attachment", ignore = true),
    })
    AttachmentEntityLink fromDTO(final CreateAttachmentEntityLinkDTO dto);
}
