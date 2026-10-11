package com.cycrilabs.vuestra.accounting.core.transactions.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.core.categories.entity.Category;

class TransactionTest {
    private static final Category GROCERIES = category();
    private static final Category RESTAURANTS = category();
    private static final Category HOUSEHOLD = category();

    @Test
    void movesItemsOfThePreviousCategory() {
        final TransactionItem item = item(GROCERIES);
        final Transaction transaction = transaction(RESTAURANTS, item);

        transaction.moveItemsFromCategory(GROCERIES);

        assertThat(item.getCategory()).isSameAs(RESTAURANTS);
    }

    @Test
    void keepsItemsWithOtherCategories() {
        final TransactionItem groceries = item(GROCERIES);
        final TransactionItem household = item(HOUSEHOLD);
        final TransactionItem inherited = item(null);
        final Transaction transaction = transaction(RESTAURANTS, groceries, household, inherited);

        transaction.moveItemsFromCategory(GROCERIES);

        assertThat(groceries.getCategory()).isSameAs(RESTAURANTS);
        assertThat(household.getCategory()).isSameAs(HOUSEHOLD);
        assertThat(inherited.getCategory()).isNull();
    }

    @Test
    void clearsItemsWhenTheCategoryIsRemoved() {
        final TransactionItem item = item(GROCERIES);
        final Transaction transaction = transaction(null, item);

        transaction.moveItemsFromCategory(GROCERIES);

        assertThat(item.getCategory()).isNull();
    }

    @Test
    void keepsItemsWhenTheCategoryIsUnchanged() {
        final Category reference = new Category();
        reference.setId(GROCERIES.getId());
        final TransactionItem item = item(GROCERIES);
        final Transaction transaction = transaction(reference, item);

        transaction.moveItemsFromCategory(GROCERIES);

        assertThat(item.getCategory()).isSameAs(GROCERIES);
    }

    private static Transaction transaction(final Category category,
            final TransactionItem... items) {
        final Transaction transaction = new Transaction();
        transaction.setCategory(category);
        transaction.setItems(new ArrayList<>(List.of(items)));
        return transaction;
    }

    private static TransactionItem item(final Category category) {
        final TransactionItem item = new TransactionItem();
        item.setCategory(category);
        return item;
    }

    private static Category category() {
        final Category category = new Category();
        category.setId(UUID.randomUUID());
        return category;
    }
}
