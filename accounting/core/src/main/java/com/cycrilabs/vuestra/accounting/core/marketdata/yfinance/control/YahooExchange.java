package com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.control;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Exchanges of Yahoo Finance with their ISO 10383 operating MIC. Yahoo identifies non-US
 * listings by a suffix of the symbol, e.g. {@code SAP.DE} for SAP on Xetra, and names the
 * exchange with an own code, e.g. {@code GER}.
 */
enum YahooExchange {
    NASDAQ("XNAS", "", "NMS", "NGM", "NCM", "NAS"),
    NYSE("XNYS", "", "NYQ"),
    NYSE_AMERICAN("XASE", "", "ASE"),
    NYSE_ARCA("ARCX", "", "PCX"),
    CBOE_BZX("BATS", "", "BTS"),
    OTC_MARKETS("OTCM", "", "PNK", "OQB", "OQX"),
    XETRA("XETR", ".DE", "GER"),
    FRANKFURT("XFRA", ".F", "FRA"),
    STUTTGART("XSTU", ".SG", "STU"),
    MUNICH("XMUN", ".MU", "MUN"),
    DUESSELDORF("XDUS", ".DU", "DUS"),
    HAMBURG("XHAM", ".HM", "HAM"),
    BERLIN("XBER", ".BE", "BER"),
    HANOVER("XHAN", ".HA", "HAN"),
    VIENNA("XWBO", ".VI", "VIE"),
    SIX("XSWX", ".SW", "EBS"),
    LONDON("XLON", ".L", "LSE"),
    PARIS("XPAR", ".PA", "PAR"),
    AMSTERDAM("XAMS", ".AS", "AMS"),
    BRUSSELS("XBRU", ".BR", "BRU"),
    LISBON("XLIS", ".LS", "LIS"),
    MILAN("XMIL", ".MI", "MIL"),
    MADRID("XMAD", ".MC", "MCE"),
    DUBLIN("XDUB", ".IR", "ISE"),
    COPENHAGEN("XCSE", ".CO", "CPH"),
    STOCKHOLM("XSTO", ".ST", "STO"),
    OSLO("XOSL", ".OL", "OSL"),
    HELSINKI("XHEL", ".HE", "HEL"),
    TORONTO("XTSE", ".TO", "TOR"),
    TSX_VENTURE("XTSX", ".V", "VAN"),
    AUSTRALIA("XASX", ".AX", "ASX"),
    HONG_KONG("XHKG", ".HK", "HKG"),
    TOKYO("XJPX", ".T", "JPX");

    private final String operatingMic;
    private final String suffix;
    private final List<String> codes;

    YahooExchange(final String operatingMic, final String suffix, final String... codes) {
        this.operatingMic = operatingMic;
        this.suffix = suffix;
        this.codes = List.of(codes);
    }

    String operatingMic() {
        return operatingMic;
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
