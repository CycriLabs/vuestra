package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.CreateCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.MoveCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.UpdateCategoryDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.DeleteCategoryDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface CategoriesCommandResource {
    @POST
    @Path("defaults")
    ProcessResponseDTO<ListDTO<CategoryDTO>> createDefaults(
            @NotNull @Valid final ProcessRequestDTO<EmptyDataDTO> request);

    @POST
    ProcessResponseDTO<CategoryDTO> create(
            @NotNull @Valid final ProcessRequestDTO<CreateCategoryDTO> payload);

    @PATCH
    @Path("{id}")
    ProcessResponseDTO<Void> update(@PathParam("id") final UUID id,
            final @NotNull @Valid ProcessRequestDTO<UpdateCategoryDTO> payload);

    @POST
    @Path("{id}/move")
    ProcessResponseDTO<Void> move(@PathParam("id") final UUID id,
            final @NotNull @Valid ProcessRequestDTO<MoveCategoryDTO> payload);

    @POST
    @Path("delete")
    ProcessResponseDTO<Void> delete(
            @NotNull @Valid final ProcessRequestDTO<DeleteCategoryDTO> payload);
}
