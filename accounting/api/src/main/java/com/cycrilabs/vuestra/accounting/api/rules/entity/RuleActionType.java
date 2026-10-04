package com.cycrilabs.vuestra.accounting.api.rules.entity;

/**
 * Change a rule makes to a matching transaction. Attributes the user changed manually are never
 * overwritten.
 */
public enum RuleActionType {
    /**
     * Value: category ID.
     */
    SET_CATEGORY,
    /**
     * Value: merchant ID.
     */
    SET_MERCHANT,
    /**
     * Value: tag ID; existing tags are kept.
     */
    ADD_TAG,
    /**
     * Value: {@code true} or {@code false}.
     */
    SET_EXCLUDED,
    /**
     * Value: {@code STANDARD}, {@code ONE_TIME}, {@code FEE} or {@code INTEREST}; transfers keep
     * their kind.
     */
    SET_KIND
}
