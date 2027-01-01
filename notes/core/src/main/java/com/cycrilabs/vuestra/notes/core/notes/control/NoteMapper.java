package com.cycrilabs.vuestra.notes.core.notes.control;

import java.util.List;
import java.util.Set;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.cycrilabs.vuestra.notes.api.notes.entity.CreateNoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteSummaryDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteVersionDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteVersionSummaryDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.UpdateNoteDTO;
import com.cycrilabs.vuestra.notes.core.notes.entity.Note;
import com.cycrilabs.vuestra.notes.core.notes.entity.NoteVersion;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface NoteMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "plainText" })
    NoteDTO toDTO(final Note entity);

    @BeanMapping(ignoreUnmappedSourceProperties = { "orderIndex", "content", "body", "plainText",
            "linkedNoteIds" })
    @Mappings(value = {
            @Mapping(target = "excerpt", ignore = true),
            @Mapping(target = "lastVisited", ignore = true),
    })
    NoteSummaryDTO toSummaryDTO(final Note entity);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "type", ignore = true),
            @Mapping(target = "tags", ignore = true),
            @Mapping(target = "plainText", ignore = true),
            @Mapping(target = "linkedNoteIds", ignore = true),
    })
    @BeanMapping(ignoreUnmappedSourceProperties = { "type", "tags", "plainText" })
    Note fromDTO(final CreateNoteDTO dto);

    /**
     * Applies the fields of a partial update that are taken over as given; fields left
     * {@code null} are kept. Notebook, expiry, tags and plain text have their own rules and are
     * set by the service.
     */
    @BeanMapping(ignoreByDefault = true,
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
            ignoreUnmappedSourceProperties = { "orderIndex", "businessModule", "businessType",
                    "businessIdentifier", "notebookId", "clearNotebook", "tags", "plainText",
                    "expiresAt", "clearExpiry" })
    @Mappings(value = {
            @Mapping(source = "name", target = "name"),
            @Mapping(source = "content", target = "content"),
            @Mapping(source = "status", target = "status"),
            @Mapping(source = "body", target = "body"),
            @Mapping(source = "type", target = "type"),
            @Mapping(source = "pinned", target = "pinned"),
    })
    void patchDTO(final UpdateNoteDTO dto, @MappingTarget final Note entity);

    @BeanMapping(ignoreUnmappedSourceProperties = { "content", "body", "plainText" })
    @Mapping(target = "size", expression = "java(size(entity))")
    NoteVersionSummaryDTO toVersionSummaryDTO(final NoteVersion entity);

    @BeanMapping(ignoreUnmappedSourceProperties = { "plainText" })
    @Mapping(target = "size", expression = "java(size(entity))")
    NoteVersionDTO toVersionDTO(final NoteVersion entity);

    /**
     * Tags are always returned in alphabetical order.
     */
    default List<String> toSortedList(final Set<String> tags) {
        return tags == null ? List.of() : tags.stream().sorted().toList();
    }

    /**
     * Size of a version in characters of its content and body.
     */
    default long size(final NoteVersion entity) {
        return (entity.getContent() == null ? 0 : entity.getContent().length())
                + (entity.getBody() == null ? 0 : entity.getBody().length());
    }
}
