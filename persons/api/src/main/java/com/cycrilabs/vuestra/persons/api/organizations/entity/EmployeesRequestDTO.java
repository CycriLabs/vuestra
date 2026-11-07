package com.cycrilabs.vuestra.persons.api.organizations.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class EmployeesRequestDTO extends PageRequestDTO {
    /**
     * Case-insensitive search in first name, last name and email of the employees.
     */
    private String search;
    /**
     * Only employees with this role. If {@code null}, employees of all roles are returned.
     */
    private OrganizationRole role;
    /**
     * Whether to include former employees, i.e. employments that ended before today.
     */
    private boolean includeFormer;
    /**
     * Only members of this team. If {@code null}, employees of all teams and without team are
     * returned.
     */
    private UUID teamId;
}
