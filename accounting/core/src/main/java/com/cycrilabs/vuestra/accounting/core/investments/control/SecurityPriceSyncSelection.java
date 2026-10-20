package com.cycrilabs.vuestra.accounting.core.investments.control;

import java.util.Set;
import java.util.UUID;

/**
 * Selects securities whose prices are synchronized when a run does not name them. Implementations
 * are CDI beans; a run synchronizes the securities of all of them, e.g. the watched ones. They are
 * called within a transaction.
 */
public interface SecurityPriceSyncSelection {
    Set<UUID> securityIds();
}
