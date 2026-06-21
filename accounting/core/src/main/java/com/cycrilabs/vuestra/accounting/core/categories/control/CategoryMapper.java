package com.cycrilabs.vuestra.accounting.core.categories.control;

import java.util.UUID;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.CreateCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.UpdateCategoryDTO;
import com.cycrilabs.vuestra.accounting.core.categories.entity.Category;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI,
        uses = { IconMapper.class })
public interface CategoryMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "parent" })
    CategoryDTO toDTO(final Category entity);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "parent", ignore = true),
    })
    Category fromDTO(final CreateCategoryDTO dto);

    @BeanMapping(ignoreByDefault = true,
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mappings(value = {
            @Mapping(source = "name", target = "name"),
            @Mapping(source = "color", target = "color"),
            @Mapping(source = "icon", target = "icon"),
    })
    void patchDTO(final UpdateCategoryDTO dto, @MappingTarget final Category entity);

    default Category categoryIdToCategory(final UUID categoryId) {
        if (categoryId == null) {
            return null;
        }

        final Category category = new Category();
        category.setId(categoryId);
        return category;
    }
}
