package com.cycrilabs.vuestra.persons.client.rest.organizations.entity;

import java.util.UUID;

import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationRole;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class EmployeesRequestParamDTO extends ListRequestParamDTO {
    /**
     * Case-insensitive search in first name, last name and email of the employees.
     */
    @QueryParam("search")
    private String search;
    @QueryParam("role")
    private OrganizationRole role;
    /**
     * Whether to include former employees, i.e. employments that ended before today.
     */
    @QueryParam("includeFormer")
    @DefaultValue("false")
    private boolean includeFormer;
    /**
     * Only members of the team.
     */
    @QueryParam("teamId")
    private UUID teamId;
}
