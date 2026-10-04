package com.cycrilabs.vuestra.accounting.api.shared.entity;

/**
 * Broad class of an asset, used to group securities and valuable assets, e.g. for the allocation
 * of a portfolio.
 */
public enum AssetClass {
    COMMODITY,
    EQUITY,
    FIXED_INCOME,
    LIQUIDITY,
    REAL_ESTATE
}
