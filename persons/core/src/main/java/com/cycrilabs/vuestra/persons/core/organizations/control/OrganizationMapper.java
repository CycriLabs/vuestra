package com.cycrilabs.vuestra.persons.core.organizations.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationRole;
import com.cycrilabs.vuestra.persons.api.persons.entity.AddressDTO;
import com.cycrilabs.vuestra.persons.core.persons.control.AddressMapper;
import com.cycrilabs.vuestra.persons.core.persons.entity.Address;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;

/**
 * Maps organizations, i.e. juristic persons, whose name is stored as first name.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI,
        uses = AddressMapper.class)
public interface OrganizationMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "personType", "firstName", "lastName",
            "settings", "loginConnectedAt" })
    @Mapping(target = "name", source = "organization.firstName")
    @Mapping(target = "id", source = "organization.id")
    @Mapping(target = "email", source = "organization.email")
    @Mapping(target = "address", source = "organization.address")
    @Mapping(target = "status", source = "organization.status")
    @Mapping(target = "creator", source = "organization.creator")
    @Mapping(target = "created", source = "organization.created")
    @Mapping(target = "updated", source = "organization.updated")
    OrganizationDTO toDTO(Person organization, OrganizationRole myRole, long employeeCount);

    @BeanMapping(ignoreUnmappedSourceProperties = { "creator", "created", "updated" })
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "creator", ignore = true)
    @Mapping(target = "created", ignore = true)
    @Mapping(target = "updated", ignore = true)
    Address fromDTO(AddressDTO dto);

    @BeanMapping(ignoreUnmappedSourceProperties = { "creator", "created", "updated" })
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "creator", ignore = true)
    @Mapping(target = "created", ignore = true)
    @Mapping(target = "updated", ignore = true)
    void updateFromDTO(AddressDTO dto, @MappingTarget Address entity);
}
