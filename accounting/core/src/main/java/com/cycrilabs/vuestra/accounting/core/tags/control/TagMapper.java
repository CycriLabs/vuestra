package com.cycrilabs.vuestra.accounting.core.tags.control;

import java.util.UUID;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.cycrilabs.vuestra.accounting.api.tags.entity.CreateTagDTO;
import com.cycrilabs.vuestra.accounting.api.tags.entity.TagDTO;
import com.cycrilabs.vuestra.accounting.api.tags.entity.UpdateTagDTO;
import com.cycrilabs.vuestra.accounting.core.tags.entity.Tag;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface TagMapper {
    TagDTO toDTO(final Tag entity);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
    })
    Tag fromDTO(final CreateTagDTO dto);

    @BeanMapping(ignoreByDefault = true,
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mappings(value = {
            @Mapping(source = "name", target = "name"),
            @Mapping(source = "color", target = "color"),
    })
    void patchDTO(final UpdateTagDTO dto, @MappingTarget final Tag entity);

    default Tag TagIdToTag(final UUID TagId) {
        if (TagId == null) {
            return null;
        }

        final Tag Tag = new Tag();
        Tag.setId(TagId);
        return Tag;
    }
}
