package com.cycrilabs.vuestra.persons.core.persons.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.persons.api.persons.entity.SettingsDTO;
import com.cycrilabs.vuestra.persons.core.persons.entity.Settings;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface SettingsMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "id" })
    SettingsDTO toDTO(final Settings entity);
}
