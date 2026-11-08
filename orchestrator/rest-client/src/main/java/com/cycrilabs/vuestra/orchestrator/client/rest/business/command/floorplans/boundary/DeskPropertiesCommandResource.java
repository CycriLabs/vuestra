package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionOrderDTO;
import com.cycrilabs.vuestra.properties.ext.entity.SavePropertyDefinitionDTO;

/**
 * Properties of the desks of a type of an organization, e.g. a monitor or a standing desk; the
 * query parameter {@code type} selects the desk type, desks if missing; changing them requires
 * the role admin or owner (HTTP 403 otherwise). Other organizations and unknown keys are
 * reported as HTTP 404, violated rules as HTTP 400 {@code VALIDATION_ERROR} with the
 * {@code PROPERTY_*} codes in the details.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface DeskPropertiesCommandResource {
    /**
     * Create a desk property at the end of the order; its key is derived from the name.
     *
     * @param organizationId The organization ID
     * @param request The definition
     * @param type The type of the desks
     * @return The created property
     */
    @POST
    ProcessResponseDTO<PropertyDefinitionDTO> create(@PathParam("id") final UUID organizationId,
            @NotNull @Valid final ProcessRequestDTO<SavePropertyDefinitionDTO> request,
            @QueryParam("type") @DefaultValue("DESK") final DeskType type);

    /**
     * Replace the definition of a desk property; its key and type stay. Desk values that no
     * longer fit are removed from the desks and the layouts.
     *
     * @param organizationId The organization ID
     * @param key The property key
     * @param request The definition
     * @return The updated property
     */
    @PUT
    @Path("{key}")
    ProcessResponseDTO<PropertyDefinitionDTO> update(@PathParam("id") final UUID organizationId,
            @PathParam("key") final String key,
            @NotNull @Valid final ProcessRequestDTO<SavePropertyDefinitionDTO> request,
            @QueryParam("type") @DefaultValue("DESK") final DeskType type);

    /**
     * Delete a desk property with its values on all desks and layouts.
     *
     * @param organizationId The organization ID
     * @param key The property key
     */
    @DELETE
    @Path("{key}")
    void delete(@PathParam("id") final UUID organizationId, @PathParam("key") final String key,
            @QueryParam("type") @DefaultValue("DESK") final DeskType type);

    /**
     * Reorder the desk properties.
     *
     * @param organizationId The organization ID
     * @param request All keys in the new order
     * @return The properties in the new order
     */
    @PUT
    ProcessResponseDTO<List<PropertyDefinitionDTO>> reorder(
            @PathParam("id") final UUID organizationId,
            @NotNull @Valid final ProcessRequestDTO<PropertyDefinitionOrderDTO> request,
            @QueryParam("type") @DefaultValue("DESK") final DeskType type);
}
