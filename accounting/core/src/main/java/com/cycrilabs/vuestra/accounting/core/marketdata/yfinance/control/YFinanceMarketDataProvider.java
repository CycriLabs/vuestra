package com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.control;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import io.quarkus.cache.CacheResult;

import com.cycrilabs.vuestra.accounting.api.marketdata.entity.InstrumentDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.QuoteDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetClass;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetSubClass;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.InstrumentIdentity;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.MarketDataProvider;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.SecurityMarketData;
import com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.entity.YFinanceInfo;
import com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.entity.YFinancePrice;
import com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.entity.YFinanceQuote;

/**
 * Market data of Yahoo Finance, read like the yfinance library does. The results are cached,
 * because Yahoo Finance limits the request rate.
 */
@ApplicationScoped
public class YFinanceMarketDataProvider implements MarketDataProvider {
    public static final String ID = "yfinance";

    private static final Pattern CURRENCY = Pattern.compile("[A-Z]{3}");
    private static final String PENCE = "GBp";
    private static final String POUND = "GBP";
    private static final Map<String, String> COUNTRY_CODES = Arrays
            .stream(Locale.getISOCountries())
            .collect(Collectors.toMap(
                    code -> Locale.of("", code).getDisplayCountry(Locale.ENGLISH),
                    Function.identity(), (first, second) -> first));

    private final YFinanceGateway gateway;
    private final Clock clock;

    @Inject
    public YFinanceMarketDataProvider(final YFinanceGateway gateway) {
        this(gateway, Clock.systemUTC());
    }

    YFinanceMarketDataProvider(final YFinanceGateway gateway, final Clock clock) {
        this.gateway = gateway;
        this.clock = clock;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    @CacheResult(cacheName = "market-data-search")
    public List<InstrumentDTO> search(final String query, final int limit) {
        return gateway.search(query, limit)
                .stream()
                .filter(quote -> quote.getSymbol() != null)
                .map(YFinanceMarketDataProvider::toInstrument)
                .toList();
    }

    @Override
    @CacheResult(cacheName = "market-data-instrument")
    public Optional<InstrumentDTO> instrument(final String symbol) {
        return gateway.info(symbol).map(info -> toInstrument(symbol, info));
    }

    @Override
    @CacheResult(cacheName = "market-data-fundamentals")
    public Optional<SecurityFundamentalsDTO> fundamentals(final InstrumentIdentity identity) {
        final String symbol = symbol(identity);
        return gateway.info(symbol).map(info -> toFundamentals(symbol, info));
    }

    @Override
    @CacheResult(cacheName = "market-data-quote")
    public Optional<QuoteDTO> quote(final InstrumentIdentity identity) {
        return gateway.price(symbol(identity)).flatMap(YFinanceMarketDataProvider::toQuote);
    }

    /**
     * Reads the price and the key figures with one quote summary. Not cached, so a
     * synchronization reads current data.
     */
    @Override
    public SecurityMarketData marketData(final InstrumentIdentity identity) {
        final String symbol = symbol(identity);
        return gateway.summary(symbol)
                .map(summary -> new SecurityMarketData(toQuote(summary.price()).orElse(null),
                        toFundamentals(symbol, summary.info())))
                .orElseGet(() -> new SecurityMarketData(null, null));
    }

    /**
     * The Yahoo symbol of a security, e.g. {@code SAP.DE} for SAP on Xetra. Tickers of unknown
     * exchanges are used as they are, so a security can also be created with the Yahoo symbol as
     * ticker.
     */
    static String symbol(final InstrumentIdentity identity) {
        final String ticker = identity.ticker().trim().toUpperCase(Locale.ROOT);
        return Optional.ofNullable(identity.exchangeOperatingMic())
                .flatMap(YahooExchange::byOperatingMic)
                .map(exchange -> exchange.symbol(ticker))
                .orElse(ticker);
    }

    private static InstrumentDTO toInstrument(final YFinanceQuote quote) {
        final InstrumentDTO dto = instrument(quote.getSymbol(), quote.getExchange(),
                quote.getQuoteType());
        dto.setName(firstNonBlank(quote.getLongname(), quote.getShortname(), quote.getSymbol()));
        dto.setExchangeName(quote.getExchDisp());
        dto.setSector(quote.getSector());
        dto.setIndustry(quote.getIndustry());
        return dto;
    }

    private static InstrumentDTO toInstrument(final String symbol, final YFinanceInfo info) {
        final InstrumentDTO dto = instrument(symbol, info.getExchange(), info.getQuoteType());
        dto.setName(firstNonBlank(info.getLongName(), info.getShortName(), symbol));
        dto.setExchangeName(info.getExchangeName());
        dto.setCurrency(currency(info.getCurrency()));
        if (dto.getCurrency() != null) {
            dto.setPrice(firstNonNull(info.getCurrentPrice(), info.getRegularMarketPrice()));
        }
        dto.setCountryCode(info.getCountry() == null ? null
                : COUNTRY_CODES.get(info.getCountry()));
        dto.setSector(info.getSector());
        dto.setIndustry(info.getIndustry());
        return dto;
    }

    private static InstrumentDTO instrument(final String symbol, final String exchangeCode,
            final String quoteType) {
        final Optional<YahooExchange> exchange = Optional.ofNullable(exchangeCode)
                .flatMap(YahooExchange::byCode);
        final InstrumentDTO dto = new InstrumentDTO();
        dto.setProvider(ID);
        dto.setSymbol(symbol);
        dto.setTicker(exchange.map(e -> e.ticker(symbol)).orElse(symbol));
        dto.setExchangeOperatingMic(exchange.map(YahooExchange::operatingMic).orElse(null));
        classify(dto, quoteType);
        return dto;
    }

    /**
     * Funds are only classified by their sub class, because Yahoo does not tell whether e.g. an
     * ETF holds stocks or bonds.
     */
    private static void classify(final InstrumentDTO dto, final String quoteType) {
        switch (quoteType == null ? "" : quoteType) {
            case "EQUITY" -> {
                dto.setAssetClass(AssetClass.EQUITY);
                dto.setAssetSubClass(AssetSubClass.STOCK);
            }
            case "ETF" -> dto.setAssetSubClass(AssetSubClass.ETF);
            case "MUTUALFUND" -> dto.setAssetSubClass(AssetSubClass.MUTUAL_FUND);
            case "CRYPTOCURRENCY" -> dto.setAssetSubClass(AssetSubClass.CRYPTOCURRENCY);
            default -> {
                // indices, currencies, futures, ... have no asset class
            }
        }
    }

    private SecurityFundamentalsDTO toFundamentals(final String symbol, final YFinanceInfo info) {
        final SecurityFundamentalsDTO dto = new SecurityFundamentalsDTO();
        dto.setProvider(ID);
        dto.setSymbol(symbol);
        dto.setCurrency(currency(info.getCurrency()));
        // keep the price of a pence quote out rather than showing it as pounds
        if (dto.getCurrency() != null) {
            dto.setPrice(firstNonNull(info.getCurrentPrice(), info.getRegularMarketPrice()));
            dto.setMarketCap(info.getMarketCap());
            dto.setTrailingEps(info.getTrailingEps());
            dto.setFiftyTwoWeekHigh(info.getFiftyTwoWeekHigh());
            dto.setFiftyTwoWeekLow(info.getFiftyTwoWeekLow());
        }
        dto.setTrailingPe(info.getTrailingPE());
        dto.setForwardPe(info.getForwardPE());
        dto.setPriceToSales(info.getPriceToSalesTrailing12Months());
        dto.setPriceToBook(info.getPriceToBook());
        dto.setPegRatio(info.getPegRatio());
        dto.setEnterpriseToEbitda(info.getEnterpriseToEbitda());
        dto.setDividendYield(info.getDividendYield());
        dto.setBeta(info.getBeta());
        dto.setProfitMargin(info.getProfitMargins());
        dto.setReturnOnEquity(info.getReturnOnEquity());
        dto.setSector(info.getSector());
        dto.setIndustry(info.getIndustry());
        dto.setRetrievedAt(Instant.now(clock));
        return dto;
    }

    /**
     * A quote without a price, a time or an ISO 4217 currency is left out. Prices in pence
     * ({@code GBp}) are converted to pounds.
     */
    private static Optional<QuoteDTO> toQuote(final YFinancePrice price) {
        final boolean pence = PENCE.equals(price.getCurrency());
        final String currency = pence ? POUND : currency(price.getCurrency());
        if (price.getRegularMarketPrice() == null || price.getRegularMarketTime() == null
                || currency == null) {
            return Optional.empty();
        }
        final ZoneId zone = Optional.ofNullable(price.getExchange())
                .flatMap(YahooExchange::byCode)
                .map(YahooExchange::zone)
                .orElse(ZoneOffset.UTC);
        final QuoteDTO dto = new QuoteDTO();
        dto.setProvider(ID);
        dto.setPrice(pence ? price.getRegularMarketPrice().movePointLeft(2)
                : price.getRegularMarketPrice());
        dto.setCurrency(currency);
        dto.setPriceTime(price.getRegularMarketTime());
        dto.setPriceDate(LocalDate.ofInstant(price.getRegularMarketTime(), zone));
        return Optional.of(dto);
    }

    /**
     * The ISO 4217 code of a Yahoo currency; {@code null} for sub units like {@code GBp} (pence).
     */
    private static String currency(final String currency) {
        return currency != null && CURRENCY.matcher(currency).matches() ? currency : null;
    }

    private static String firstNonBlank(final String... values) {
        return Arrays.stream(values)
                .filter(value -> value != null && !value.isBlank())
                .map(String::trim)
                .findFirst()
                .orElse(null);
    }

    @SafeVarargs
    private static <T> T firstNonNull(final T... values) {
        return Arrays.stream(values).filter(Objects::nonNull).findFirst().orElse(null);
    }
}
