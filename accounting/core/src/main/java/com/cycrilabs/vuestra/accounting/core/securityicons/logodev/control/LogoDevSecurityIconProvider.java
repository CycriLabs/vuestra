package com.cycrilabs.vuestra.accounting.core.securityicons.logodev.control;

import static java.util.Map.entry;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;

import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetSubClass;
import com.cycrilabs.vuestra.accounting.core.securityicons.control.SecurityIconImage;
import com.cycrilabs.vuestra.accounting.core.securityicons.control.SecurityIconProvider;
import com.cycrilabs.vuestra.accounting.core.securityicons.control.SecurityIdentifiers;

/**
 * Company logos of the <a href="https://www.logo.dev/docs/logo-images/introduction">Logo.dev
 * image CDN</a>, read by the backend with the publishable key; Logo.dev allows storing them and
 * serving them from own servers. Missing logos are requested with {@code fallback=404}.
 * <p>
 * Crypto currencies are resolved by their base currency, other securities by their ticker if
 * Logo.dev knows their exchange and else by their ISIN.
 * <p>
 * A plain HTTP client is used instead of a REST client on purpose: the platform registers OIDC
 * filters for all REST clients, and the access tokens of the platform must not be sent to
 * Logo.dev.
 */
@ApplicationScoped
public class LogoDevSecurityIconProvider implements SecurityIconProvider {
    static final String ID = "logo-dev";
    private static final int OK = 200;
    private static final int NOT_FOUND = 404;

    /**
     * Suffix Logo.dev expects after the ticker of a listing, by the operating MIC of its exchange;
     * US listings have none.
     */
    private static final Map<String, String> TICKER_SUFFIXES = Map.ofEntries(
            entry("XNAS", ""), entry("XNYS", ""), entry("XASE", ""), entry("ARCX", ""),
            entry("BATS", ""), entry("OTCM", ""),
            entry("XTSE", ".TO"), entry("XTSX", ".V"), entry("XMEX", ".MX"),
            entry("BVMF", ".SA"),
            // Logo.dev looks up the other German exchanges if a symbol is not listed on the
            // named one, so Hanover, which it has no suffix for, is looked up on Xetra
            entry("XETR", ".DE"), entry("XFRA", ".F"), entry("XSTU", ".SG"),
            entry("XMUN", ".MU"), entry("XDUS", ".DU"), entry("XHAM", ".HM"),
            entry("XBER", ".BE"), entry("XHAN", ".DE"),
            entry("XLON", ".L"), entry("XDUB", ".IR"), entry("XPAR", ".PA"),
            entry("XAMS", ".AS"), entry("XBRU", ".BR"), entry("XLIS", ".LS"),
            entry("XMAD", ".MC"), entry("XMIL", ".MI"), entry("XSWX", ".SW"),
            entry("XWBO", ".VI"), entry("XSTO", ".ST"), entry("XOSL", ".OL"),
            entry("XCSE", ".CO"), entry("XHEL", ".HE"), entry("XICE", ".IC"),
            entry("XWAR", ".WA"), entry("XPRA", ".PR"), entry("XBUD", ".BD"),
            entry("XIST", ".IS"),
            entry("XJPX", ".T"), entry("XHKG", ".HK"), entry("XSHG", ".SS"),
            entry("XSHE", ".SZ"), entry("XTAI", ".TW"), entry("XKRX", ".KS"),
            entry("XNSE", ".NS"), entry("XBOM", ".BO"), entry("XSES", ".SI"),
            entry("XASX", ".AX"), entry("XNZE", ".NZ"),
            entry("XTAE", ".TA"), entry("XSAU", ".SR"), entry("XJSE", ".JO"));

    private final LogoDevConfig config;
    private final HttpClient http;

    public LogoDevSecurityIconProvider(final LogoDevConfig config) {
        this.config = config;
        this.http = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public boolean isAvailable() {
        return token().isPresent();
    }

    /**
     * @throws IllegalStateException if Logo.dev cannot be reached or answers neither with an
     *         image nor with 404
     */
    @Override
    public Optional<SecurityIconImage> fetch(final SecurityIdentifiers identifiers) {
        final Optional<String> token = token();
        final Optional<String> path = path(identifiers);
        if (token.isEmpty() || path.isEmpty()) {
            return Optional.empty();
        }
        final HttpResponse<byte[]> response = get(url(path.get(), token.get()));
        if (response.statusCode() == NOT_FOUND) {
            return Optional.empty();
        }
        final String mediaType = response.headers().firstValue("Content-Type").orElse("");
        if (response.statusCode() != OK || !mediaType.startsWith("image/")
                || response.body().length == 0) {
            throw new IllegalStateException("Logo.dev answered the request of " + path.get()
                    + " with HTTP " + response.statusCode() + " (" + mediaType + ")");
        }
        return Optional.of(new SecurityIconImage(mediaType, response.body()));
    }

    private Optional<String> token() {
        return config.token().map(String::trim).filter(token -> !token.isEmpty());
    }

    private HttpResponse<byte[]> get(final String url) {
        final HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(config.timeout())
                .GET()
                .build();
        try {
            return http.send(request, BodyHandlers.ofByteArray());
        } catch (final IOException e) {
            throw new IllegalStateException("Logo.dev cannot be reached: " + e.getMessage(), e);
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("The request to Logo.dev was interrupted", e);
        }
    }

    /**
     * The path of the logo at Logo.dev, e.g. {@code ticker/SAP.DE}; empty if it cannot be
     * resolved by the identifiers.
     */
    static Optional<String> path(final SecurityIdentifiers identifiers) {
        final String ticker = trimToNull(identifiers.ticker());
        if (identifiers.assetSubClass() == AssetSubClass.CRYPTOCURRENCY) {
            return Optional.ofNullable(ticker).map(t -> "crypto/" + encode(baseCurrency(t)));
        }
        if (ticker != null && identifiers.exchangeOperatingMic() != null) {
            final String suffix = TICKER_SUFFIXES.get(
                    identifiers.exchangeOperatingMic().toUpperCase(Locale.ROOT));
            if (suffix != null) {
                return Optional.of("ticker/" + encode(ticker + suffix));
            }
        }
        return Optional.ofNullable(trimToNull(identifiers.isin()))
                .map(isin -> "isin/" + encode(isin));
    }

    String url(final String path, final String token) {
        final StringBuilder url = new StringBuilder(config.url().replaceAll("/+$", ""))
                .append('/')
                .append(path)
                .append("?token=").append(encode(token))
                .append("&size=").append(config.size())
                .append("&format=").append(encode(config.format()));
        if (!config.monogramFallback()) {
            url.append("&fallback=404");
        }
        return url.toString();
    }

    /**
     * The base currency of a crypto ticker, e.g. {@code BTC} of {@code BTC-USD}.
     */
    private static String baseCurrency(final String ticker) {
        final int separator = ticker.indexOf('-');
        return separator > 0 ? ticker.substring(0, separator) : ticker;
    }

    private static String encode(final String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private static String trimToNull(final String value) {
        return value == null || value.isBlank() ? null : value.trim().toUpperCase(Locale.ROOT);
    }
}
