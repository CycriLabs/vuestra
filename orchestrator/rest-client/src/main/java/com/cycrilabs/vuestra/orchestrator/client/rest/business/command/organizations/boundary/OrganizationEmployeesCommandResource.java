package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.organizations.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.AddEmployeeDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.EmployeeDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.UpdateEmploymentDTO;

/**
 * Commands on the employees of an organization; require the role admin or owner. Errors are
 * answered as for {@link OrganizationsCommandResource}; granting or revoking the role owner by
 * others than owners is rejected with HTTP 403, demoting, ending or removing the last owner with
 * HTTP 400 {@code VALIDATION_ERROR}.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface OrganizationEmployeesCommandResource {
    /**
     * Employ an existing person by ID, or a person by name and optional email. A person with the
     * email is reused, otherwise a natural person is created and connected on its first login.
     *
     * @param organizationId The organization ID
     * @param request The employee to add
     * @return The added employee
     */
    @POST
    ProcessResponseDTO<EmployeeDTO> add(@PathParam("id") final UUID organizationId,
            @NotNull @Valid final ProcessRequestDTO<AddEmployeeDTO> request);

    /**
     * Replace job title, role and dates of an employment.
     *
     * @param organizationId The organization ID
     * @param employmentId The employment ID
     * @param request The employment data
     * @return The updated employee
     */
    @PUT
    @Path("{employmentId}")
    ProcessResponseDTO<EmployeeDTO> update(@PathParam("id") final UUID organizationId,
            @PathParam("employmentId") final UUID employmentId,
            @NotNull @Valid final ProcessRequestDTO<UpdateEmploymentDTO> request);

    /**
     * Remove an employment; the person is kept.
     *
     * @param organizationId The organization ID
     * @param employmentId The employment ID
     */
    @DELETE
    @Path("{employmentId}")
    void remove(@PathParam("id") final UUID organizationId,
            @PathParam("employmentId") final UUID employmentId);
}
