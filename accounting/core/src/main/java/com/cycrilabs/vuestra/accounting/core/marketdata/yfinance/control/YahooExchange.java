package com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.control;

import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Exchanges of Yahoo Finance with their ISO 10383 operating MIC. Yahoo identifies non-US
 * listings by a suffix of the symbol, e.g. {@code SAP.DE} for SAP on Xetra, and names the
 * exchange with an own code, e.g. {@code GER}.
 */
enum YahooExchange {
    NASDAQ("XNAS", "", "America/New_York", "NMS", "NGM", "NCM", "NAS"),
    NYSE("XNYS", "", "America/New_York", "NYQ"),
    NYSE_AMERICAN("XASE", "", "America/New_York", "ASE"),
    NYSE_ARCA("ARCX", "", "America/New_York", "PCX"),
    CBOE_BZX("BATS", "", "America/New_York", "BTS"),
    OTC_MARKETS("OTCM", "", "America/New_York", "PNK", "OQB", "OQX"),
    XETRA("XETR", ".DE", "Europe/Berlin", "GER"),
    FRANKFURT("XFRA", ".F", "Europe/Berlin", "FRA"),
    STUTTGART("XSTU", ".SG", "Europe/Berlin", "STU"),
    MUNICH("XMUN", ".MU", "Europe/Berlin", "MUN"),
    DUESSELDORF("XDUS", ".DU", "Europe/Berlin", "DUS"),
    HAMBURG("XHAM", ".HM", "Europe/Berlin", "HAM"),
    BERLIN("XBER", ".BE", "Europe/Berlin", "BER"),
    HANOVER("XHAN", ".HA", "Europe/Berlin", "HAN"),
    VIENNA("XWBO", ".VI", "Europe/Vienna", "VIE"),
    SIX("XSWX", ".SW", "Europe/Zurich", "EBS"),
    LONDON("XLON", ".L", "Europe/London", "LSE"),
    PARIS("XPAR", ".PA", "Europe/Paris", "PAR"),
    AMSTERDAM("XAMS", ".AS", "Europe/Amsterdam", "AMS"),
    BRUSSELS("XBRU", ".BR", "Europe/Brussels", "BRU"),
    LISBON("XLIS", ".LS", "Europe/Lisbon", "LIS"),
    MILAN("XMIL", ".MI", "Europe/Rome", "MIL"),
    MADRID("XMAD", ".MC", "Europe/Madrid", "MCE"),
    DUBLIN("XDUB", ".IR", "Europe/Dublin", "ISE"),
    COPENHAGEN("XCSE", ".CO", "Europe/Copenhagen", "CPH"),
    STOCKHOLM("XSTO", ".ST", "Europe/Stockholm", "STO"),
    OSLO("XOSL", ".OL", "Europe/Oslo", "OSL"),
    HELSINKI("XHEL", ".HE", "Europe/Helsinki", "HEL"),
    TORONTO("XTSE", ".TO", "America/Toronto", "TOR"),
    TSX_VENTURE("XTSX", ".V", "America/Toronto", "VAN"),
    AUSTRALIA("XASX", ".AX", "Australia/Sydney", "ASX"),
    HONG_KONG("XHKG", ".HK", "Asia/Hong_Kong", "HKG"),
    TOKYO("XJPX", ".T", "Asia/Tokyo", "JPX");

    private final String operatingMic;
    private final String suffix;
    private final ZoneId zone;
    private final List<String> codes;

    YahooExchange(final String operatingMic, final String suffix, final String zone,
            final String... codes) {
        this.operatingMic = operatingMic;
        this.suffix = suffix;
        this.zone = ZoneId.of(zone);
        this.codes = List.of(codes);
    }

    String operatingMic() {
        return operatingMic;
    }

    /**
     * Time zone of the exchange, which decides the trading day of a price.
     */
    ZoneId zone() {
        return zone;
    }

    static Optional<YahooExchange> byCode(final String code) {
        return Arrays.stream(values()).filter(exchange -> exchange.codes.contains(code)).findFirst();
    }

    static Optional<YahooExchange> byOperatingMic(final String operatingMic) {
        return Arrays.stream(values())
                .filter(exchange -> exchange.operatingMic.equalsIgnoreCase(operatingMic))
                .findFirst();
    }

    /**
     * The Yahoo symbol of a ticker listed on this exchange, e.g. {@code SAP.DE}.
     */
    String symbol(final String ticker) {
        return ticker + suffix;
    }

    /**
     * The ticker of a Yahoo symbol listed on this exchange, e.g. {@code SAP} of {@code SAP.DE}.
     */
    String ticker(final String symbol) {
        return !suffix.isEmpty() && symbol.endsWith(suffix)
                ? symbol.substring(0, symbol.length() - suffix.length())
                : symbol;
    }
}
