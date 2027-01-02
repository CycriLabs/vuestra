package com.cycrilabs.vuestra.accounting.core.categories.control;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.categories.boundary.CategoriesService;
import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryClassification;
import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.CreateCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.DeleteCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.InvalidCategoryException;
import com.cycrilabs.vuestra.accounting.api.categories.entity.Icon;
import com.cycrilabs.vuestra.accounting.api.categories.entity.MoveCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.UpdateCategoryDTO;
import com.cycrilabs.vuestra.accounting.core.categories.boundary.CategoriesRepository;
import com.cycrilabs.vuestra.accounting.core.categories.entity.Category;
import com.cycrilabs.vuestra.accounting.core.categories.entity.DefaultCategory;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class CategoriesServiceImpl implements CategoriesService {
    private final CategoriesRepository repository;
    private final CategoryMapper mapper;

    @Override
    public ListDTO<CategoryDTO> createDefaults() {
        final Long categoryCount = repository.count();
        // create defaults only if the repository is empty
        if (categoryCount.longValue() > 0) {
            throw new InvalidCategoryException(
                    "Categories already exist. Cannot create defaults.");
        }

        for (final DefaultCategory defaultCategory : DefaultCategory.values()) {
            final Category category = new Category();
            category.setName(defaultCategory.getKey());
            category.setColor(defaultCategory.getColor());
            category.setIcon(Icon.fromValue(defaultCategory.getIcon()));
            category.setClassification(defaultCategory.getClassification());
            repository.persist(category);
        }

        return readAll();
    }

    @Override
    public CategoryDTO create(final CreateCategoryDTO payload) {
        final Category parent = findParent(payload.getParentId());
        final CategoryClassification classification =
                CategoryValidator.validateNew(parent, payload.getClassification());

        final Category entity = mapper.fromDTO(payload);
        entity.setParent(parent);
        entity.setClassification(classification);
        repository.persist(entity);
        return mapper.toDTO(entity);
    }

    public ListDTO<CategoryDTO> readAll() {
        final List<CategoryDTO> result = repository.findAll()
                .map(mapper::toDTO)
                .toList();
        return new ListDTO<>(result, Long.valueOf(result.size()));
    }

    @Override
    public Map<UUID, CategoryDTO> readAllAsMap() {
        return repository.findAll()
                .map(mapper::toDTO)
                .collect(Collectors.toMap(CategoryDTO::getId, Function.identity()));
    }

    @Override
    public ListDTO<CategoryDTO> read(final PageRequestDTO listRequestParam) {
        final List<CategoryDTO> result =
                repository.find(listRequestParam.getTop(), listRequestParam.getSkip())
                        .map(mapper::toDTO)
                        .toList();
        final Long count = repository.count();
        return new ListDTO<>(result, count);
    }

    @Override
    public CategoryDTO read(final UUID id) throws DataNotFoundException {
        final Category entity = repository.findById(id);
        return mapper.toDTO(entity);
    }

    @Override
    public void update(final UUID id, final UpdateCategoryDTO payload)
            throws DataNotFoundException {
        final Category entity = repository.findById(id);
        CategoryValidator.validateClassificationChange(entity, payload.getClassification());
        mapper.patchDTO(payload, entity);

        // subcategories always have the classification of their root category
        if (entity.isRoot()) {
            repository.findChildren(entity)
                    .forEach(child -> child.setClassification(entity.getClassification()));
        }
    }

    @Override
    public void move(final UUID id, final MoveCategoryDTO payload) throws DataNotFoundException {
        final Category entity = repository.findById(id);
        final Category parent = findParent(payload.getParentId());
        CategoryValidator.validateMove(entity, parent,
                parent != null && !repository.findChildren(entity).isEmpty());
        // budgets drop allocations of categories that are no longer root categories and add
        // new root categories when they are read
        entity.setParent(parent);
    }

    private Category findParent(final UUID parentId) {
        if (parentId == null) {
            return null;
        }
        try {
            return repository.findById(parentId);
        } catch (final DataNotFoundException e) {
            throw new InvalidCategoryException("Parent category does not exist");
        }
    }

    @Override
    public void delete(final UUID id, final DeleteCategoryDTO payload)
            throws DataNotFoundException {
        if (payload.getNewCategory() != null && payload.getNewCategory().equals(id)) {
            throw new IllegalStateException(
                    "Cannot delete category and set it as new category at the same time.");
        }

        final Category entity = repository.findById(id);
        if (payload.getNewCategory() != null) {
            final Category newCategory = repository.findById(payload.getNewCategory());
            repository.deleteCategory(entity, newCategory);
        } else {
            repository.deleteCategory(entity);
        }
    }

    @Override
    public void deleteAll() {
        repository.deleteAll();
    }
}
