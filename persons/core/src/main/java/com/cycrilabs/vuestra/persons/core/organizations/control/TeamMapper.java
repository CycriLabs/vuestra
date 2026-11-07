package com.cycrilabs.vuestra.persons.core.organizations.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.persons.api.organizations.entity.TeamDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.TeamMemberDTO;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Employment;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Team;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface TeamMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "creator", "created", "updated",
            "members" })
    @Mapping(target = "organizationId", source = "organization.id")
    @Mapping(target = "memberCount", ignore = true)
    @Mapping(target = "members", ignore = true)
    TeamDTO toDTO(Team entity);

    @BeanMapping(ignoreUnmappedSourceProperties = { "organization", "role", "startDate",
            "creator", "created", "updated" })
    @Mapping(target = "employmentId", source = "id")
    @Mapping(target = "personId", source = "person.id")
    @Mapping(target = "firstName", source = "person.firstName")
    @Mapping(target = "lastName", source = "person.lastName")
    @Mapping(target = "email", source = "person.email")
    TeamMemberDTO toMemberDTO(Employment entity);
}
