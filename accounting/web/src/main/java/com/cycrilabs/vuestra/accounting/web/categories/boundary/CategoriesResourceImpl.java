package com.cycrilabs.vuestra.accounting.web.categories.boundary;

import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.categories.boundary.CategoriesService;
import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.CreateCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.DeleteCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.UpdateCategoryDTO;
import com.cycrilabs.vuestra.accounting.client.rest.categories.boundary.CategoriesResource;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class CategoriesResourceImpl implements CategoriesResource {
    private final CategoriesService controller;

    @Override
    public ListDTO<CategoryDTO> createDefaults() {
        try {
            return controller.createDefaults();
        } catch (final IllegalStateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public CategoryDTO create(final CreateCategoryDTO payload) {
        return controller.create(payload);
    }

    @Override
    public ListDTO<CategoryDTO> read(final ListRequestParamDTO listRequestParam) {
        return controller.read(PageRequestDTO.builder()
                .top(listRequestParam.getTop())
                .skip(listRequestParam.getSkip())
                .sort(listRequestParam.getSort()
                        .stream()
                        .map(sort -> SortRequestDTO.builder()
                                .field(sort.getField())
                                .order(sort.getOrder())
                                .build())
                        .collect(Collectors.toSet()))
                .build());
    }

    @Override
    public CategoryDTO read(final UUID id) {
        try {
            return controller.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public Response update(final UUID id, final UpdateCategoryDTO payload) {
        try {
            controller.update(id, payload);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public Response delete(final UUID id, final DeleteCategoryDTO payload) {
        try {
            controller.delete(id, payload);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final IllegalStateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public Response deleteAll() {
        controller.deleteAll();
        return Response.noContent().build();
    }
}
