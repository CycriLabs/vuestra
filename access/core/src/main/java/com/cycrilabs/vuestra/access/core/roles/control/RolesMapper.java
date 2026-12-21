package com.cycrilabs.vuestra.access.core.roles.control;

import java.util.Collection;
import java.util.List;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.access.api.roles.entity.RoleAssignmentDTO;
import com.cycrilabs.vuestra.access.api.roles.entity.RoleDTO;
import com.cycrilabs.vuestra.access.core.roles.entity.Role;
import com.cycrilabs.vuestra.access.core.roles.entity.RoleAssignment;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface RolesMapper {
    RoleDTO toDTO(Role role, long assignmentCount);

    @BeanMapping(ignoreUnmappedSourceProperties = { "id", "role", "updated" })
    RoleAssignmentDTO toDTO(RoleAssignment assignment);

    default List<String> sorted(final Collection<String> permissions) {
        return permissions.stream().sorted().toList();
    }
}
