package com.cycrilabs.vuestra.persons.api.organizations.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.persons.api.persons.entity.AddressDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonStatus;
import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
public class OrganizationDTO extends BaseDTO {
    private UUID id;
    private String name;
    private String email;
    private AddressDTO address;
    private PersonStatus status;
    /**
     * Role of the current person within the organization.
     */
    private OrganizationRole myRole;
    /**
     * Number of active employees, i.e. employments that have not ended.
     */
    private long employeeCount;
}
