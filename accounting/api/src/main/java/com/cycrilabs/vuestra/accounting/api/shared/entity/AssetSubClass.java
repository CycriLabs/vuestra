package com.cycrilabs.vuestra.accounting.api.shared.entity;

/**
 * Refinement of the {@link AssetClass}, e.g. {@link #ETF} or {@link #STOCK} for equity. The sub
 * class is independent of the class, because the same instrument can be classified differently
 * (e.g. a bond ETF is an ETF with fixed income).
 */
public enum AssetSubClass {
    BOND,
    CASH,
    COMMODITY,
    CRYPTOCURRENCY,
    ETF,
    MUTUAL_FUND,
    PRECIOUS_METAL,
    PRIVATE_EQUITY,
    STOCK
}
