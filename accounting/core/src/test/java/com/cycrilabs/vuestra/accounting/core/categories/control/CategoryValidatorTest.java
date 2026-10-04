package com.cycrilabs.vuestra.accounting.core.categories.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryClassification;
import com.cycrilabs.vuestra.accounting.api.categories.entity.InvalidCategoryException;
import com.cycrilabs.vuestra.accounting.core.categories.entity.Category;

class CategoryValidatorTest {
    private static Category category(final CategoryClassification classification,
            final Category parent) {
        final Category category = new Category();
        category.setClassification(classification);
        category.setParent(parent);
        return category;
    }

    @Test
    void rootCategoriesDefaultToExpense() {
        assertThat(CategoryValidator.validateNew(null, null))
                .isEqualTo(CategoryClassification.EXPENSE);
        assertThat(CategoryValidator.validateNew(null, CategoryClassification.INCOME))
                .isEqualTo(CategoryClassification.INCOME);
    }

    @Test
    void subcategoriesInheritTheClassificationOfTheirParent() {
        final Category income = category(CategoryClassification.INCOME, null);

        assertThat(CategoryValidator.validateNew(income, null))
                .isEqualTo(CategoryClassification.INCOME);
        assertThat(CategoryValidator.validateNew(income, CategoryClassification.INCOME))
                .isEqualTo(CategoryClassification.INCOME);
        assertThatThrownBy(() -> CategoryValidator.validateNew(income,
                CategoryClassification.EXPENSE))
                .isInstanceOf(InvalidCategoryException.class);
    }

    @Test
    void rejectsMoreThanTwoLevels() {
        final Category food = category(CategoryClassification.EXPENSE, null);
        final Category groceries = category(CategoryClassification.EXPENSE, food);

        assertThatThrownBy(() -> CategoryValidator.validateNew(groceries, null))
                .isInstanceOf(InvalidCategoryException.class);
    }

    @Test
    void onlyRootCategoriesCanChangeTheirClassification() {
        final Category food = category(CategoryClassification.EXPENSE, null);
        final Category groceries = category(CategoryClassification.EXPENSE, food);

        assertThatCode(() -> CategoryValidator.validateClassificationChange(food,
                CategoryClassification.INCOME)).doesNotThrowAnyException();
        assertThatCode(() -> CategoryValidator.validateClassificationChange(groceries,
                CategoryClassification.EXPENSE)).doesNotThrowAnyException();
        assertThatCode(() -> CategoryValidator.validateClassificationChange(groceries, null))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> CategoryValidator.validateClassificationChange(groceries,
                CategoryClassification.INCOME))
                .isInstanceOf(InvalidCategoryException.class);
    }

    @Test
    void resolvesRootCategory() {
        final Category food = category(CategoryClassification.EXPENSE, null);
        final Category groceries = category(CategoryClassification.EXPENSE, food);

        assertThat(CategoryTree.rootOf(groceries)).isSameAs(food);
        assertThat(CategoryTree.rootOf(food)).isSameAs(food);
        assertThat(CategoryTree.rootOf(null)).isNull();
    }
}
