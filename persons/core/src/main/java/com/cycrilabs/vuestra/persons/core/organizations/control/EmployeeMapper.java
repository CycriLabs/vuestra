package com.cycrilabs.vuestra.persons.core.organizations.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.persons.api.organizations.entity.EmployeeDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.LoginStatus;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Employment;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface EmployeeMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "organization", "creator", "created",
            "updated" })
    @Mapping(target = "employmentId", source = "id")
    @Mapping(target = "personId", source = "person.id")
    @Mapping(target = "firstName", source = "person.firstName")
    @Mapping(target = "lastName", source = "person.lastName")
    @Mapping(target = "email", source = "person.email")
    @Mapping(target = "loginStatus", source = "person")
    @Mapping(target = "teams", ignore = true)
    EmployeeDTO toDTO(Employment entity);

    default LoginStatus toLoginStatus(final Person person) {
        if (person.getLoginConnectedAt() != null) {
            return LoginStatus.CONNECTED;
        }
        return person.getEmail() == null ? LoginStatus.NO_EMAIL : LoginStatus.NOT_CONNECTED;
    }
}
