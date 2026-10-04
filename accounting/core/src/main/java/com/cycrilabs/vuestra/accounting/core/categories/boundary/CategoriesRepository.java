package com.cycrilabs.vuestra.accounting.core.categories.boundary;

import java.text.MessageFormat;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.core.budgets.entity.BudgetCategory;
import com.cycrilabs.vuestra.accounting.core.categories.entity.Category;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@ApplicationScoped
public class CategoriesRepository {
    private final AuthenticatedUser authenticatedUser;

    @Inject
    @PersistenceUnit("accounting")
    EntityManager entityManager;

    public void persist(final Category entity) {
        entity.setCreator(authenticatedUser.getCreator());
        entityManager.persist(entity);
    }

    public Stream<Category> findAll() {
        return entityManager.createNamedQuery(Category.FIND_ALL, Category.class)
                .getResultStream();
    }

    public Stream<Category> find(final Integer top, final Integer skip) {
        return entityManager.createNamedQuery(Category.FIND_ALL, Category.class)
                .setFirstResult(skip.intValue())
                .setMaxResults(top.intValue())
                .getResultStream();
    }

    public Long count() {
        return entityManager.createNamedQuery(Category.COUNT_ALL, Long.class)
                .getSingleResult();
    }

    public Category findById(final UUID id) throws DataNotFoundException {
        // use find here to directly trigger the SQL request instead of getReference() for proxy
        // in contrast to getReference(), no EntityNotFoundException is thrown if the entity is
        // not found; instead, null is returned
        final Category entity = entityManager.find(Category.class, id);
        if (entity == null) {
            final String message =
                    MessageFormat.format("No Category with given ID \"{0}\" found", id);
            throw new DataNotFoundException(message);
        }
        return entity;
    }

    public List<Category> findChildren(final Category parent) {
        return entityManager.createNamedQuery(Category.FIND_CHILDREN, Category.class)
                .setParameter("parentId", parent.getId())
                .getResultList();
    }

    /**
     * Turns the subcategories of the given category into root categories.
     */
    private void detachChildren(final Category entity) {
        entityManager.createQuery("UPDATE Category c SET c.parent = null WHERE c.parent = :parent")
                .setParameter("parent", entity)
                .executeUpdate();
    }

    /**
     * Removes the budget allocations of the category.
     */
    private void deleteBudgetCategories(final Category entity) {
        entityManager.createNamedQuery(BudgetCategory.DELETE_BY_CATEGORY)
                .setParameter("category", entity)
                .executeUpdate();
    }

    public void deleteCategory(final Category entity, final Category newCategory) {
        detachChildren(entity);
        deleteBudgetCategories(entity);
        // First, replace the category in all transactions with the new category
        entityManager.createQuery(
                        "UPDATE TransactionItem t SET t.category = :newCategory WHERE t.category = :oldCategory")
                .setParameter("newCategory", newCategory)
                .setParameter("oldCategory", entity)
                .executeUpdate();
        entityManager.createQuery(
                        "UPDATE Transaction t SET t.category = :newCategory WHERE t.category = :oldCategory")
                .setParameter("newCategory", newCategory)
                .setParameter("oldCategory", entity)
                .executeUpdate();

        // Then delete the category
        entityManager.remove(entity);
    }

    public void deleteCategory(final Category entity) {
        detachChildren(entity);
        deleteBudgetCategories(entity);
        // First, set all transaction categories to null for this specific category
        entityManager.createQuery(
                        "UPDATE TransactionItem t SET t.category = null WHERE t.category = :category")
                .setParameter("category", entity)
                .executeUpdate();
        entityManager.createQuery(
                        "UPDATE Transaction t SET t.category = null WHERE t.category = :category")
                .setParameter("category", entity)
                .executeUpdate();

        // Then delete the category
        entityManager.remove(entity);
    }

    public void deleteAll() {
        // TODO: as soon as we support multiple users/tenants, we need to filter by user/tenant
        //  to avoid deleting categories of other users/tenants
        // First, set all transaction categories to null to avoid foreign key constraint violations
        entityManager.createQuery(
                        "Update TransactionItem t SET t.category = null WHERE t.category IS NOT NULL")
                .executeUpdate();
        entityManager.createQuery(
                        "UPDATE Transaction t SET t.category = null WHERE t.category IS NOT NULL")
                .executeUpdate();

        entityManager.createNamedQuery(BudgetCategory.DELETE_ALL).executeUpdate();

        // Then delete all categories, subcategories first because of the parent reference
        entityManager.createQuery("DELETE FROM Category c WHERE c.parent IS NOT NULL")
                .executeUpdate();
        entityManager.createQuery("DELETE FROM Category c")
                .executeUpdate();
    }
}
