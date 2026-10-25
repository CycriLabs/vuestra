package com.cycrilabs.vuestra.accounting.core.securityicons.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import java.util.function.Supplier;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetSubClass;

class SecurityIconsTest {
    private static final SecurityIdentifiers SAP =
            new SecurityIdentifiers("SAP", "XETR", "DE0007164600", AssetSubClass.STOCK);

    private static SecurityIcons icons(final Supplier<Optional<SecurityIconProvider>> active) {
        return new SecurityIcons(new SecurityIconProviders(null, null) {
            @Override
            public Optional<SecurityIconProvider> active() {
                return active.get();
            }
        });
    }

    private static SecurityIconProvider provider(final Optional<String> iconUrl) {
        return new SecurityIconProvider() {
            @Override
            public String id() {
                return "fake";
            }

            @Override
            public Optional<String> iconUrl(final SecurityIdentifiers identifiers) {
                return iconUrl;
            }
        };
    }

    @Test
    void servesTheIconOfTheProvider() {
        assertThat(icons(() -> Optional.of(provider(Optional.of("https://icons/SAP"))))
                .iconUrl(SAP)).isEqualTo("https://icons/SAP");
    }

    @Test
    void servesNoIconIfTheProviderHasNone() {
        assertThat(icons(() -> Optional.of(provider(Optional.empty()))).iconUrl(SAP)).isNull();
    }

    @Test
    void servesNoIconIfTheIconsAreDisabled() {
        assertThat(icons(Optional::empty).iconUrl(SAP)).isNull();
    }

    @Test
    void servesNoIconIfTheProviderIsUnknown() {
        assertThat(icons(() -> {
            throw new IllegalStateException("Unknown security icon provider fake");
        }).iconUrl(SAP)).isNull();
    }

    @Test
    void servesNoIconIfTheProviderFails() {
        final SecurityIconProvider failing = new SecurityIconProvider() {
            @Override
            public String id() {
                return "failing";
            }

            @Override
            public Optional<String> iconUrl(final SecurityIdentifiers identifiers) {
                throw new IllegalStateException("Provider down");
            }
        };

        assertThat(icons(() -> Optional.of(failing)).iconUrl(SAP)).isNull();
    }
}
