package com.cycrilabs.vuestra.accounting.core.reporting.control;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

@ConfigMapping(prefix = "vuestra.accounting.reporting")
public interface ReportingConfig {
    /**
     * Currency of reports if no currency is requested (ISO 4217 code).
     */
    @WithDefault("EUR")
    String currency();
}
