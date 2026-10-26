package com.cycrilabs.vuestra.attachments.core.folders.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Condition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.cycrilabs.vuestra.attachments.api.folders.entity.CreateDocumentFolderDTO;
import com.cycrilabs.vuestra.attachments.api.folders.entity.DocumentFolderDTO;
import com.cycrilabs.vuestra.attachments.api.folders.entity.UpdateDocumentFolderDTO;
import com.cycrilabs.vuestra.attachments.core.folders.entity.DocumentFolder;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface DocumentFolderMapper {
    @Mapping(target = "documentCount", ignore = true)
    DocumentFolderDTO toDTO(final DocumentFolder entity);

    default DocumentFolderDTO toDTO(final DocumentFolder entity, final long documentCount) {
        final DocumentFolderDTO dto = toDTO(entity);
        dto.setDocumentCount(documentCount);
        return dto;
    }

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
    })
    DocumentFolder fromDTO(final CreateDocumentFolderDTO dto);

    /**
     * Applies a partial update. Fields that are {@code null} remain unchanged, a blank name is
     * ignored. The parent is validated and set by the service.
     */
    @BeanMapping(ignoreByDefault = true,
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
            ignoreUnmappedSourceProperties = { "parentId", "clearParent" })
    @Mappings(value = {
            @Mapping(source = "name", target = "name", conditionQualifiedByName = "notBlank"),
    })
    void patchEntity(final UpdateDocumentFolderDTO dto,
            @MappingTarget final DocumentFolder entity);

    @Condition
    @Named("notBlank")
    default boolean isNotBlank(final String value) {
        return value != null && !value.isBlank();
    }
}
