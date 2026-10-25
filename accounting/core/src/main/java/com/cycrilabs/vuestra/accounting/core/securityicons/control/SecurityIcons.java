package com.cycrilabs.vuestra.accounting.core.securityicons.control;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.marketdata.entity.InstrumentDTO;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;

import io.quarkus.logging.Log;

/**
 * Resolves the icons of securities with the configured {@link SecurityIconProvider}. An icon is
 * optional: if it is disabled, cannot be resolved or the provider fails, no icon is served, so
 * reading a security never fails because of its icon.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class SecurityIcons {
    private final SecurityIconProviders providers;

    /**
     * The URL of the icon of the security; {@code null} if none is available.
     */
    public String iconUrl(final Security security) {
        return iconUrl(SecurityIdentifiers.of(security));
    }

    /**
     * The URL of the icon of the instrument; {@code null} if none is available.
     */
    public String iconUrl(final InstrumentDTO instrument) {
        return iconUrl(SecurityIdentifiers.of(instrument));
    }

    public String iconUrl(final SecurityIdentifiers identifiers) {
        try {
            return providers.active()
                    .flatMap(provider -> provider.iconUrl(identifiers))
                    .orElse(null);
        } catch (final RuntimeException e) {
            Log.warnf("No icon for the security %s: %s", identifiers.ticker(), e.getMessage());
            return null;
        }
    }
}
