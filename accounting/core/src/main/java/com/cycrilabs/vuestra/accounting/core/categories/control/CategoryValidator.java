package com.cycrilabs.vuestra.accounting.core.categories.control;

import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryClassification;
import com.cycrilabs.vuestra.accounting.api.categories.entity.InvalidCategoryException;
import com.cycrilabs.vuestra.accounting.core.categories.entity.Category;

/**
 * Validates the rules of the category hierarchy:
 * <ul>
 *     <li>categories have at most two levels, so a parent must be a root category,</li>
 *     <li>subcategories have the classification of their parent.</li>
 * </ul>
 */
public final class CategoryValidator {
    private CategoryValidator() {
    }

    /**
     * Resolves the classification of a new category and validates its parent.
     *
     * @param parent the parent of the new category, {@code null} for a root category
     * @param classification the requested classification, may be {@code null}
     * @return the classification of the new category
     * @throws InvalidCategoryException if a rule is violated
     */
    public static CategoryClassification validateNew(final Category parent,
            final CategoryClassification classification) {
        if (parent == null) {
            return classification == null ? CategoryClassification.EXPENSE : classification;
        }
        if (!parent.isRoot()) {
            throw new InvalidCategoryException(
                    "Subcategories cannot have subcategories; choose a root category as parent");
        }
        if (classification != null && classification != parent.getClassification()) {
            throw new InvalidCategoryException(
                    "A subcategory must have the classification of its parent ("
                            + parent.getClassification() + ")");
        }
        return parent.getClassification();
    }

    /**
     * Validates a change of the classification of an existing category.
     *
     * @param category the category to change
     * @param classification the new classification, may be {@code null}
     * @throws InvalidCategoryException if the category is a subcategory and the classification
     *                                  differs from its parent
     */
    public static void validateClassificationChange(final Category category,
            final CategoryClassification classification) {
        if (classification == null || classification == category.getClassification()) {
            return;
        }
        if (!category.isRoot()) {
            throw new InvalidCategoryException(
                    "The classification of a subcategory is defined by its parent");
        }
    }
}
