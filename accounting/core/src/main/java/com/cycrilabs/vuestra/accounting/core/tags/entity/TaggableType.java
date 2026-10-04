package com.cycrilabs.vuestra.accounting.core.tags.entity;

/**
 * Types of records that can be tagged, stored in {@link Taggable#getType()}.
 */
public final class TaggableType {
    public static final String TRANSACTION = "transaction";
    public static final String TRADE = "trade";
    public static final String VALUATION = "valuation";

    private TaggableType() {
    }
}
