package com.cycrilabs.vuestra.access.core.permissions.control;

import java.util.List;
import java.util.Optional;

import io.smallrye.config.ConfigMapping;

@ConfigMapping(prefix = "vuestra.access")
public interface AccessConfig {
    /**
     * Emails of the persons that get the administrator role when they sign in, to bootstrap the
     * role administration of a new installation.
     */
    Optional<List<String>> initialAdministrators();
}
