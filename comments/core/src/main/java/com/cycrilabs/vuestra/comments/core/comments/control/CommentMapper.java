package com.cycrilabs.vuestra.comments.core.comments.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CreateCommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.UpdateCommentDTO;
import com.cycrilabs.vuestra.comments.core.comments.entity.Comment;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface CommentMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "deleted" })
    @Mappings(value = {
            @Mapping(target = "relatedEntities", ignore = true)
    })
    CommentDTO toDTO(final Comment entity);

    @BeanMapping(ignoreUnmappedSourceProperties = { "relatedEntities" })
    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "deleted", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true)
    })
    Comment fromDTO(final CreateCommentDTO dto);

    @BeanMapping(ignoreByDefault = true,
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mappings(value = {
            @Mapping(source = "content", target = "content"),
            @Mapping(source = "status", target = "status")
    })
    void patchDTO(final UpdateCommentDTO dto, @MappingTarget final Comment entity);
}
