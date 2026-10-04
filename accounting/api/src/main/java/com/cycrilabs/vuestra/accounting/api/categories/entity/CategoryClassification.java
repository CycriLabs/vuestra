package com.cycrilabs.vuestra.accounting.api.categories.entity;

/**
 * Specifies whether a category groups income or expenses. Subcategories always have the
 * classification of their parent.
 */
public enum CategoryClassification {
    INCOME,
    EXPENSE
}
