package com.cycrilabs.vuestra.accounting.client.rest.categories.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.CreateCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.DeleteCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.MoveCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.UpdateCategoryDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface CategoriesResource {
    @POST
    @Path("defaults")
    ListDTO<CategoryDTO> createDefaults();

    @POST
    CategoryDTO create(@NotNull @Valid final CreateCategoryDTO payload);

    @GET
    ListDTO<CategoryDTO> read(@BeanParam @Valid final ListRequestParamDTO listRequestParam);

    @GET
    @Path("{id}")
    CategoryDTO read(@PathParam("id") final UUID id);

    @PATCH
    @Path("{id}")
    Response update(@PathParam("id") final UUID id,
            final @NotNull @Valid UpdateCategoryDTO payload);

    @POST
    @Path("{id}/move")
    Response move(@PathParam("id") final UUID id, final @NotNull @Valid MoveCategoryDTO payload);

    @POST
    @Path("{id}")
    Response delete(@PathParam("id") final UUID id, final @Valid DeleteCategoryDTO payload);

    @DELETE
    Response deleteAll();
}

