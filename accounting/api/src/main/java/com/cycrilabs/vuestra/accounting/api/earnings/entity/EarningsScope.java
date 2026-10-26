package com.cycrilabs.vuestra.accounting.api.earnings.entity;

/**
 * Securities whose earnings the earnings calendar shows.
 */
public enum EarningsScope {
    /**
     * The watched and the held securities.
     */
    ALL,
    /**
     * The securities on the watchlist.
     */
    WATCHED,
    /**
     * The securities held today in any investment account.
     */
    OWNED
}
