package com.cycrilabs.vuestra.accounting.core.earnings.control;

import java.util.Set;
import java.util.UUID;

/**
 * Selects securities whose earnings are synchronized. Implementations are CDI beans; a run
 * synchronizes the securities of all of them once, e.g. the watched and the held ones. They are
 * called within a transaction.
 */
public interface EarningsSyncSelection {
    Set<UUID> securityIds();
}
