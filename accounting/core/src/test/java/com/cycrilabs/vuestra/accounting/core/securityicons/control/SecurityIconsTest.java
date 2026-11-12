package com.cycrilabs.vuestra.accounting.core.securityicons.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityIconDTO;
import com.cycrilabs.vuestra.accounting.core.investments.control.SecurityCreated;
import com.cycrilabs.vuestra.integrations.securityicons.api.boundary.SecurityIconProvider;
import com.cycrilabs.vuestra.integrations.securityicons.api.entity.SecurityIconImage;
import com.cycrilabs.vuestra.integrations.securityicons.api.entity.SecurityIdentifiers;
import com.cycrilabs.vuestra.integrations.shared.entity.InstrumentType;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

class SecurityIconsTest {
    private static final Instant NOW = Instant.parse("2026-10-25T12:00:00Z");
    private static final Duration MAX_AGE = Duration.ofDays(30);
    private static final SecurityIconImage LOGO = new SecurityIconImage("image/png",
            new byte[] { 1, 2, 3 });

    private final UUID sap = UUID.randomUUID();
    private final FakeProvider provider = new FakeProvider();
    private final FakeProviders providers = new FakeProviders(provider);
    private final FakeStore store = new FakeStore(sap);
    private final SecurityIcons icons = new SecurityIcons(providers, new FakeConfig(), store,
            Runnable::run, Clock.fixed(NOW, ZoneOffset.UTC));

    private SecurityIconDTO stored(final SecurityIconImage image, final Instant retrievedAt) {
        return new SecurityIconDTO(sap, image == null ? null : image.mediaType(),
                image == null ? null : image.content(), retrievedAt);
    }

    @Test
    void looksUpAndStoresTheIconWithTheFirstRequest() throws DataNotFoundException {
        provider.image = Optional.of(LOGO);

        final SecurityIconDTO icon = icons.read(sap);

        assertThat(icon.getContent()).isEqualTo(LOGO.content());
        assertThat(icon.getMediaType()).isEqualTo("image/png");
        assertThat(provider.requests).isEqualTo(1);
        assertThat(store.icons.get(sap).getRetrievedAt()).isEqualTo(NOW);
    }

    @Test
    void servesAFreshStoredIconWithoutTheProvider() throws DataNotFoundException {
        store.icons.put(sap, stored(LOGO, NOW.minus(Duration.ofDays(29))));

        assertThat(icons.read(sap).getContent()).isEqualTo(LOGO.content());
        assertThat(provider.requests).isZero();
    }

    @Test
    void servesAStaleIconAndRefreshesItInTheBackground() throws DataNotFoundException {
        final SecurityIconImage newLogo = new SecurityIconImage("image/png", new byte[] { 9 });
        store.icons.put(sap, stored(LOGO, NOW.minus(MAX_AGE)));
        provider.image = Optional.of(newLogo);

        final SecurityIconDTO icon = icons.read(sap);

        assertThat(icon.getContent()).isEqualTo(LOGO.content());
        assertThat(provider.requests).isEqualTo(1);
        assertThat(store.icons.get(sap).getContent()).isEqualTo(newLogo.content());
    }

    @Test
    void storesThatTheProviderHasNoIcon() {
        assertThatThrownBy(() -> icons.read(sap)).isInstanceOf(DataNotFoundException.class)
                .hasMessageContaining("has no icon");
        assertThat(store.icons.get(sap).getContent()).isNull();

        assertThatThrownBy(() -> icons.read(sap)).isInstanceOf(DataNotFoundException.class);
        assertThat(provider.requests).isEqualTo(1);
    }

    @Test
    void storesNothingIfTheProviderFails() {
        provider.failure = new IllegalStateException("Logo.dev answered with HTTP 500");

        assertThatThrownBy(() -> icons.read(sap)).isInstanceOf(DataNotFoundException.class);
        assertThat(store.icons).isEmpty();
    }

    @Test
    void readsNoIconOfAnUnknownSecurity() {
        assertThatThrownBy(() -> icons.read(UUID.randomUUID()))
                .isInstanceOf(DataNotFoundException.class)
                .hasMessageContaining("No security");
        assertThat(provider.requests).isZero();
    }

    @Test
    void readsNoIconIfTheIconsAreDisabled() {
        providers.disabled = true;

        assertThatThrownBy(() -> icons.read(sap)).isInstanceOf(DataNotFoundException.class);
        assertThat(provider.requests).isZero();
        assertThat(store.icons).isEmpty();
    }

    @Test
    void readsNoIconIfTheProviderIsUnavailable() {
        provider.available = false;

        assertThatThrownBy(() -> icons.read(sap)).isInstanceOf(DataNotFoundException.class);
        assertThat(provider.requests).isZero();
    }

    @Test
    void reportsWhetherSecuritiesHaveAnIcon() {
        final UUID withIcon = UUID.randomUUID();
        final UUID withoutIcon = UUID.randomUUID();
        store.icons.put(withIcon, stored(LOGO, NOW));
        store.icons.put(withoutIcon, stored(null, NOW));

        final Map<UUID, Boolean> availability =
                icons.availability(List.of(withIcon, withoutIcon, sap));

        assertThat(availability).containsEntry(withIcon, true)
                .containsEntry(withoutIcon, false)
                .doesNotContainKey(sap);
    }

    @Test
    void reportsNoIconsIfTheIconsAreDisabled() {
        final UUID withIcon = UUID.randomUUID();
        store.icons.put(withIcon, stored(LOGO, NOW));
        providers.disabled = true;

        assertThat(icons.availability(List.of(withIcon, sap))).containsEntry(withIcon, true)
                .containsEntry(sap, false);
    }

    @Test
    void looksUpTheIconOfACreatedSecurity() {
        provider.image = Optional.of(LOGO);

        icons.onCreated(new SecurityCreated(sap));

        assertThat(store.icons.get(sap).getContent()).isEqualTo(LOGO.content());
    }

    @Test
    void looksUpNothingForACreatedSecurityIfTheIconsAreDisabled() {
        providers.disabled = true;

        icons.onCreated(new SecurityCreated(sap));

        assertThat(provider.requests).isZero();
    }

    private record FakeConfig() implements SecurityIconsConfig {
        @Override
        public String provider() {
            return "fake";
        }

        @Override
        public Duration maxAge() {
            return MAX_AGE;
        }
    }

    private static class FakeProvider implements SecurityIconProvider {
        private Optional<SecurityIconImage> image = Optional.empty();
        private RuntimeException failure;
        private boolean available = true;
        private int requests;

        @Override
        public String id() {
            return "fake";
        }

        @Override
        public boolean isAvailable() {
            return available;
        }

        @Override
        public Optional<SecurityIconImage> fetch(final SecurityIdentifiers identifiers) {
            requests++;
            if (failure != null) {
                throw failure;
            }
            return image;
        }
    }

    private static class FakeProviders extends SecurityIconProviders {
        private final SecurityIconProvider provider;
        private boolean disabled;

        FakeProviders(final SecurityIconProvider provider) {
            super(null, null);
            this.provider = provider;
        }

        @Override
        public Optional<SecurityIconProvider> active() {
            return disabled ? Optional.empty() : Optional.of(provider);
        }
    }

    private static class FakeStore extends SecurityIconStore {
        private final List<UUID> securities = new ArrayList<>();
        private final Map<UUID, SecurityIconDTO> icons = new HashMap<>();

        FakeStore(final UUID... securities) {
            super(null, null);
            this.securities.addAll(List.of(securities));
        }

        @Override
        public Optional<SecurityIdentifiers> findIdentifiers(final UUID securityId) {
            return securities.contains(securityId)
                   ? Optional.of(new SecurityIdentifiers("SAP", "XETR", "DE0007164600",
                    InstrumentType.STOCK))
                   : Optional.empty();
        }

        @Override
        public Optional<SecurityIconDTO> find(final UUID securityId) {
            return Optional.ofNullable(icons.get(securityId));
        }

        @Override
        public Map<UUID, Boolean> findAvailability(final Collection<UUID> securityIds) {
            final Map<UUID, Boolean> availability = new HashMap<>();
            securityIds.stream()
                    .filter(icons::containsKey)
                    .forEach(id -> availability.put(id, icons.get(id).getContent() != null));
            return availability;
        }

        @Override
        public void save(final UUID securityId, final String provider,
                final Optional<SecurityIconImage> image, final Instant retrievedAt) {
            icons.put(securityId, new SecurityIconDTO(securityId,
                    image.map(SecurityIconImage::mediaType).orElse(null),
                    image.map(SecurityIconImage::content).orElse(null), retrievedAt));
        }
    }
}
