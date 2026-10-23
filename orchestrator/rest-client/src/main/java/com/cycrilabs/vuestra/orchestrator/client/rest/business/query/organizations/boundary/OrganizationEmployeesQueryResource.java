package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.organizations.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.persons.api.organizations.entity.EmployeeDTO;
import com.cycrilabs.vuestra.persons.client.rest.organizations.entity.EmployeesRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface OrganizationEmployeesQueryResource {
    /**
     * Get the employees of an organization of the current person, ordered by name unless sorted
     * otherwise; other organizations are reported as HTTP 404.
     *
     * @param organizationId The organization ID
     * @param requestParams Search, role and former employees filter, paging and sorting
     * @return List of employees
     */
    @GET
    ListDTO<EmployeeDTO> read(@PathParam("id") final UUID organizationId,
            @BeanParam @Valid final EmployeesRequestParamDTO requestParams);
}
