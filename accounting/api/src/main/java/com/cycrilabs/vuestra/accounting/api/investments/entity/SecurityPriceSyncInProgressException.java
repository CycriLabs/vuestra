package com.cycrilabs.vuestra.accounting.api.investments.entity;

/**
 * Exception thrown when a price synchronization is started while another one is running.
 */
public class SecurityPriceSyncInProgressException extends RuntimeException {
    public SecurityPriceSyncInProgressException() {
        super("A security-price synchronization is already running");
    }
}
