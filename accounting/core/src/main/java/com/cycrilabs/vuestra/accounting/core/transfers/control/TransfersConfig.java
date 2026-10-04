package com.cycrilabs.vuestra.accounting.core.transfers.control;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

@ConfigMapping(prefix = "vuestra.accounting.transfers")
public interface TransfersConfig {
    /**
     * Maximum number of days between the two transactions of a transfer.
     */
    @WithDefault("4")
    int maxDateDifferenceDays();
}
