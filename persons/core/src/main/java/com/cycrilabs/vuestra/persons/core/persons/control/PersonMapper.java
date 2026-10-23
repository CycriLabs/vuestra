package com.cycrilabs.vuestra.persons.core.persons.control;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Mappings;

import com.cycrilabs.vuestra.persons.api.persons.entity.CreatePersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI, uses = {
        AddressMapper.class, SettingsMapper.class })
public interface PersonMapper {
    PersonDTO toDTO(final Person entity);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "status", ignore = true),
            @Mapping(target = "loginConnectedAt", ignore = true),
            @Mapping(target = "address", ignore = true),
            @Mapping(target = "settings", ignore = true)
    })
    Person fromDTO(final CreatePersonDTO dto);
}
