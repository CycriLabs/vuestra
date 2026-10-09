package com.cycrilabs.vuestra.notes.core.notes.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.cycrilabs.vuestra.notes.api.notes.entity.CreateNoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.UpdateNoteDTO;
import com.cycrilabs.vuestra.notes.core.notes.entity.Note;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface NoteMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "notebookId" })
    NoteDTO toDTO(final Note entity);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "notebookId", ignore = true),
    })
    Note fromDTO(final CreateNoteDTO dto);

    @BeanMapping(ignoreByDefault = true,
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
            ignoreUnmappedSourceProperties = { "orderIndex", "businessModule", "businessType",
                    "businessIdentifier" })
    @Mappings(value = {
            @Mapping(source = "name", target = "name"),
            @Mapping(source = "content", target = "content"),
            @Mapping(source = "status", target = "status"),
    })
    void patchDTO(final UpdateNoteDTO dto, @MappingTarget final Note entity);
}
