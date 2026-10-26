package com.cycrilabs.vuestra.accounting.core.earnings.alphavantage.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class CsvTest {
    @Test
    void readsQuotedFieldsWithCommasAndQuotes() {
        assertThat(Csv.parse("""
                symbol,name,estimate\r
                ARLP,"ALLIANCE RESOURCE PARTNERS, L.P.",0.82\r
                X,"THE ""X"" COMPANY",\r
                """)).containsExactly(
                List.of("symbol", "name", "estimate"),
                List.of("ARLP", "ALLIANCE RESOURCE PARTNERS, L.P.", "0.82"),
                List.of("X", "THE \"X\" COMPANY", ""));
    }

    @Test
    void readsLinesEndedByLineFeedAndALastLineWithoutEnd() {
        assertThat(Csv.parse("a,b\n\n1,2")).containsExactly(List.of("a", "b"), List.of("1", "2"));
    }

    @Test
    void readsNothingFromAnEmptyText() {
        assertThat(Csv.parse("")).isEmpty();
    }
}
