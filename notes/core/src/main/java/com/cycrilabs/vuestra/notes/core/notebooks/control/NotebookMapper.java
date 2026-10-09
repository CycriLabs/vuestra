package com.cycrilabs.vuestra.notes.core.notebooks.control;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Mappings;

import com.cycrilabs.vuestra.notes.api.notebooks.entity.CreateNotebookDTO;
import com.cycrilabs.vuestra.notes.api.notebooks.entity.NotebookDTO;
import com.cycrilabs.vuestra.notes.core.notebooks.entity.Notebook;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface NotebookMapper {
    @Mapping(target = "noteCount", ignore = true)
    NotebookDTO toDTO(final Notebook entity);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
    })
    Notebook fromDTO(final CreateNotebookDTO dto);
}
