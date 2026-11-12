package com.cycrilabs.vuestra.accounting.core.earnings.control;

import com.cycrilabs.vuestra.integrations.earnings.api.boundary.EarningsDataProvider;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

@ConfigMapping(prefix = "vuestra.accounting.earnings")
public interface EarningsConfig {
    /**
     * Id of the {@link EarningsDataProvider} to use, e.g. {@code eulerpool}; {@code none}
     * disables earnings data.
     */
    @WithDefault("none")
    String provider();
}
