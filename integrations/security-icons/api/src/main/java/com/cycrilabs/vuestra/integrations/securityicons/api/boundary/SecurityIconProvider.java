package com.cycrilabs.vuestra.integrations.securityicons.api.boundary;

import java.util.Optional;

import com.cycrilabs.vuestra.integrations.securityicons.api.entity.SecurityIconImage;
import com.cycrilabs.vuestra.integrations.securityicons.api.entity.SecurityIdentifiers;

/**
 * Source of icons of securities, e.g. the company logos of Logo.dev. Implementations are CDI
 * beans identified by their {@link #id()}, by which the caller selects the one to use. They map
 * the identifiers of a security to their own and keep their credentials and settings to
 * themselves, so the icons should be served by the caller and not loaded from the provider by
 * clients.
 */
public interface SecurityIconProvider {
    String id();

    /**
     * Whether the provider is configured to read icons, e.g. has its credentials; an unavailable
     * provider is treated like disabled icons.
     */
    default boolean isAvailable() {
        return true;
    }

    /**
     * Reads the icon of the security; empty if the identifiers are not enough to resolve one or
     * the provider has none.
     *
     * @throws RuntimeException if the provider cannot be reached or its response is invalid
     */
    Optional<SecurityIconImage> fetch(SecurityIdentifiers identifiers);
}
