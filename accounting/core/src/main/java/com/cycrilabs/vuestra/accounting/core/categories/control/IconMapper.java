package com.cycrilabs.vuestra.accounting.core.categories.control;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.accounting.api.categories.entity.Icon;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface IconMapper {
    default String toDTO(final Icon icon) {
        if (icon == null) {
            return null;
        }
        return icon.getValue();
    }

    default Icon fromDTO(final String dto) {
        return Icon.fromValue(dto);
    }
}
