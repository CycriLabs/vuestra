package com.cycrilabs.vuestra.accounting.api.investments.entity;

public enum TradeType {
    BUY,
    SELL,
    /**
     * Distribution of earnings of a held security. It does not change the quantity held; the
     * account receives the dividend minus the fee.
     */
    DIVIDEND
}
