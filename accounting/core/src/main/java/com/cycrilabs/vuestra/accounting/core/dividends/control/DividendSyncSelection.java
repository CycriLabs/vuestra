package com.cycrilabs.vuestra.accounting.core.dividends.control;

import java.util.Set;
import java.util.UUID;

/**
 * Selects securities whose dividends are synchronized. Implementations are CDI beans; a run
 * synchronizes the securities of all of them, e.g. the held ones. They are called within a
 * transaction.
 */
public interface DividendSyncSelection {
    Set<UUID> securityIds();
}
