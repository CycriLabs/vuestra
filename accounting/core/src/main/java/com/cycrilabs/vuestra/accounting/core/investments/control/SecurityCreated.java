package com.cycrilabs.vuestra.accounting.core.investments.control;

import java.util.UUID;

/**
 * CDI event fired when a security is created; observers that call external services observe it
 * after the transaction succeeded.
 */
public record SecurityCreated(UUID securityId) {
}
