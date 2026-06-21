package com.cycrilabs.vuestra.persons.core.persons.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.persons.api.persons.entity.AddressDTO;
import com.cycrilabs.vuestra.persons.core.persons.entity.Address;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface AddressMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "id" })
    AddressDTO toDTO(final Address entity);
}
