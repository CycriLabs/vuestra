package com.cycrilabs.vuestra.accounting.api.categories.boundary;

import java.util.Map;
import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.CreateCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.DeleteCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.MoveCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.UpdateCategoryDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface CategoriesService {
    ListDTO<CategoryDTO> createDefaults();

    CategoryDTO create(CreateCategoryDTO payload);

    CategoryDTO read(UUID id) throws DataNotFoundException;

    ListDTO<CategoryDTO> read(PageRequestDTO pageRequest);

    void update(UUID id, UpdateCategoryDTO payload) throws DataNotFoundException;

    /**
     * Moves the category to another parent or makes it a root category. Its transactions keep
     * the category; reports and budgets roll them up to the new root.
     */
    void move(UUID id, MoveCategoryDTO payload) throws DataNotFoundException;

    void delete(UUID id, DeleteCategoryDTO payload) throws DataNotFoundException;

    void deleteAll();

    Map<UUID, CategoryDTO> readAllAsMap();
}

