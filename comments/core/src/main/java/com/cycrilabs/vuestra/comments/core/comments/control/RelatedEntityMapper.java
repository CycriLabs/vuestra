package com.cycrilabs.vuestra.comments.core.comments.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Mappings;

import com.cycrilabs.vuestra.comments.api.comments.entity.CreateRelatedEntityDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.RelatedEntityDTO;
import com.cycrilabs.vuestra.comments.core.comments.entity.RelatedEntity;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface RelatedEntityMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "comment" })
    RelatedEntityDTO toDTO(final RelatedEntity entity);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            // the creator and the comment are set when mapping the comment
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "comment", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true)
    })
    RelatedEntity fromDTO(final CreateRelatedEntityDTO dto);
}
