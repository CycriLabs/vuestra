package com.cycrilabs.vuestra.accounting.core.categories.control;

import com.cycrilabs.vuestra.accounting.core.categories.entity.Category;

/**
 * Helper for the category hierarchy.
 */
public final class CategoryTree {
    private CategoryTree() {
    }

    /**
     * Returns the root category of the given category, i.e. the category itself for root
     * categories and the parent for subcategories. Reports and budgets use the root category to
     * roll up subcategories.
     *
     * @param category the category, may be {@code null}
     * @return the root category or {@code null} if no category was given
     */
    public static Category rootOf(final Category category) {
        Category current = category;
        while (current != null && current.getParent() != null) {
            current = current.getParent();
        }
        return current;
    }
}
