package com.cycrilabs.vuestra.comments.core.comments.control;

import java.util.ArrayList;

import org.mapstruct.AfterMapping;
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

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI,
        uses = { RelatedEntityMapper.class })
public interface CommentMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "deleted" })
    CommentDTO toDTO(final Comment entity);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "deleted", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true)
    })
    Comment fromDTO(final CreateCommentDTO dto);

    /**
     * Links the related entities to the comment, which also passes the creator of the comment on to
     * them.
     */
    @AfterMapping
    default void linkRelatedEntities(final CreateCommentDTO dto,
            @MappingTarget final Comment entity) {
        if (entity.getRelatedEntities() == null) {
            entity.setRelatedEntities(new ArrayList<>());
        }
        entity.getRelatedEntities()
                .forEach(relatedEntity -> {
                    relatedEntity.setComment(entity);
                    relatedEntity.setCreator(entity.getCreator());
                });
    }

    @BeanMapping(ignoreByDefault = true,
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mappings(value = {
            @Mapping(source = "content", target = "content"),
            @Mapping(source = "status", target = "status")
    })
    void patchDTO(final UpdateCommentDTO dto, @MappingTarget final Comment entity);
}
