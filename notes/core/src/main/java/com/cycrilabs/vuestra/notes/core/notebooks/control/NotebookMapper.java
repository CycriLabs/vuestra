package com.cycrilabs.vuestra.notes.core.notebooks.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Condition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.cycrilabs.vuestra.notes.api.notebooks.entity.CreateNotebookDTO;
import com.cycrilabs.vuestra.notes.api.notebooks.entity.NotebookDTO;
import com.cycrilabs.vuestra.notes.api.notebooks.entity.UpdateNotebookDTO;
import com.cycrilabs.vuestra.notes.core.notebooks.entity.Notebook;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface NotebookMapper {
    @Mapping(target = "noteCount", ignore = true)
    NotebookDTO toDTO(final Notebook entity);

    default NotebookDTO toDTO(final Notebook entity, final long noteCount) {
        final NotebookDTO dto = toDTO(entity);
        dto.setNoteCount(noteCount);
        return dto;
    }

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
    })
    Notebook fromDTO(final CreateNotebookDTO dto);

    /**
     * Applies a partial update. Fields that are {@code null} remain unchanged, a blank name is
     * ignored. The parent is validated and set by the service.
     */
    @BeanMapping(ignoreByDefault = true,
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
            ignoreUnmappedSourceProperties = { "parentId", "clearParent" })
    @Mappings(value = {
            @Mapping(source = "name", target = "name", conditionQualifiedByName = "notBlank"),
            @Mapping(source = "color", target = "color"),
            @Mapping(source = "icon", target = "icon"),
            @Mapping(source = "orderIndex", target = "orderIndex"),
    })
    void patchEntity(final UpdateNotebookDTO dto, @MappingTarget final Notebook entity);

    @Condition
    @Named("notBlank")
    default boolean isNotBlank(final String value) {
        return value != null && !value.isBlank();
    }
}
