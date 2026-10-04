package com.cycrilabs.vuestra.accounting.api.rules.entity;

/**
 * Attribute of a transaction that a rule condition checks.
 */
public enum RuleConditionType {
    /**
     * Name (description) of the transaction; operators {@code CONTAINS} and {@code EQUALS},
     * case-insensitive.
     */
    NAME,
    /**
     * Merchant ID; operators {@code EQUALS} and {@code IS_EMPTY}.
     */
    MERCHANT,
    /**
     * Account ID; operator {@code EQUALS}.
     */
    ACCOUNT,
    /**
     * Category ID; operators {@code EQUALS} and {@code IS_EMPTY}.
     */
    CATEGORY,
    /**
     * Absolute amount; operators {@code EQUALS}, {@code GREATER_THAN} and {@code LESS_THAN}.
     */
    AMOUNT,
    /**
     * Group of nested conditions combined with the operator {@code AND} or {@code OR}.
     */
    COMPOUND
}
