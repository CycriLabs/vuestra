package com.cycrilabs.vuestra.accounting.core.securityicons.control;

import java.time.Duration;

import com.cycrilabs.vuestra.integrations.securityicons.api.boundary.SecurityIconProvider;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

@ConfigMapping(prefix = "vuestra.accounting.security-icons")
public interface SecurityIconsConfig {
    /**
     * Id of the {@link SecurityIconProvider} to use, e.g. {@code logo-dev}; {@code none} disables
     * the icons.
     */
    @WithDefault("none")
    String provider();

    /**
     * Age after which a stored icon, or the information that a security has none, is read from
     * the provider again; the stored one is served until then.
     */
    @WithDefault("30D")
    Duration maxAge();
}
