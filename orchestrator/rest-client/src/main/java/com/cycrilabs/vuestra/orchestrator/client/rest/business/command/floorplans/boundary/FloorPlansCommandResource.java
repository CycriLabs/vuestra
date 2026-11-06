package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary;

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
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.entity.FloorPlanImageDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.entity.UploadFloorPlanImageProcessRequestDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanClosureDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanClosureDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.SaveFloorPlanLayoutDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateFloorPlanDTO;

/**
 * Floor plans of an organization; all commands require the role admin or owner (HTTP 403
 * otherwise). Floor plans of other organizations are reported as HTTP 404.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface FloorPlansCommandResource {
    /**
     * Create a floor plan with an empty layout.
     *
     * @param organizationId The organization ID
     * @param request Name and building of the floor plan
     * @return The created floor plan
     */
    @POST
    ProcessResponseDTO<FloorPlanDTO> create(@PathParam("id") final UUID organizationId,
            @NotNull @Valid final ProcessRequestDTO<CreateFloorPlanDTO> request);

    /**
     * Replace name and building of a floor plan.
     *
     * @param organizationId The organization ID
     * @param floorPlanId The floor plan ID
     * @param request Name and building of the floor plan
     * @return The updated floor plan
     */
    @PUT
    @Path("{floorPlanId}")
    ProcessResponseDTO<FloorPlanDTO> update(@PathParam("id") final UUID organizationId,
            @PathParam("floorPlanId") final UUID floorPlanId,
            @NotNull @Valid final ProcessRequestDTO<UpdateFloorPlanDTO> request);

    /**
     * Save the layout of a floor plan and keep its desks in sync with the desk markers; HTTP 409
     * if the floor plan has been changed by someone else since the given version.
     *
     * @param organizationId The organization ID
     * @param floorPlanId The floor plan ID
     * @param request The layout and the version it is based on
     * @return The floor plan with layout, desks and the new version
     */
    @PUT
    @Path("{floorPlanId}/layout")
    ProcessResponseDTO<FloorPlanDTO> saveLayout(@PathParam("id") final UUID organizationId,
            @PathParam("floorPlanId") final UUID floorPlanId,
            @NotNull @Valid final ProcessRequestDTO<SaveFloorPlanLayoutDTO> request);

    /**
     * Upload a background image (PNG, JPEG or WebP, at most 10 MB; HTTP 415 and 413 otherwise).
     * The layout references it by the returned {@code ref}, e.g. {@code Floor.image}.
     *
     * @param organizationId The organization ID
     * @param floorPlanId The floor plan ID
     * @param request The image and an optional display name
     * @return ID and reference of the image
     */
    @POST
    @Path("{floorPlanId}/images")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    ProcessResponseDTO<FloorPlanImageDTO> uploadImage(@PathParam("id") final UUID organizationId,
            @PathParam("floorPlanId") final UUID floorPlanId,
            @NotNull final UploadFloorPlanImageProcessRequestDTO request);

    /**
     * Delete a floor plan with its desks and their bookings.
     *
     * @param organizationId The organization ID
     * @param floorPlanId The floor plan ID
     */
    @DELETE
    @Path("{floorPlanId}")
    void delete(@PathParam("id") final UUID organizationId,
            @PathParam("floorPlanId") final UUID floorPlanId);

    /**
     * Close the floor plan from one day until another, both inclusive; desks cannot be booked on
     * these days. Existing bookings are kept.
     *
     * @param organizationId The organization ID
     * @param floorPlanId The floor plan ID
     * @param request Start, end and optional reason of the closure
     * @return The created closure
     */
    @POST
    @Path("{floorPlanId}/closures")
    ProcessResponseDTO<FloorPlanClosureDTO> createClosure(
            @PathParam("id") final UUID organizationId,
            @PathParam("floorPlanId") final UUID floorPlanId,
            @NotNull @Valid final ProcessRequestDTO<CreateFloorPlanClosureDTO> request);

    /**
     * Delete a closure of the floor plan.
     *
     * @param organizationId The organization ID
     * @param floorPlanId The floor plan ID
     * @param closureId The closure ID
     */
    @DELETE
    @Path("{floorPlanId}/closures/{closureId}")
    void deleteClosure(@PathParam("id") final UUID organizationId,
            @PathParam("floorPlanId") final UUID floorPlanId,
            @PathParam("closureId") final UUID closureId);
}
