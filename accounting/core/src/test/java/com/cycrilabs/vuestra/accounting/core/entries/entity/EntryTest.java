package com.cycrilabs.vuestra.accounting.core.entries.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.core.valuations.entity.Valuation;

class EntryTest {
    @Test
    void splitsIssueDateIntoDateAndTime() {
        final Entry entry = new Valuation();
        entry.setIssueDate(LocalDateTime.of(2026, 2, 15, 14, 32, 10));

        assertThat(entry.getDate()).isEqualTo(LocalDate.of(2026, 2, 15));
        assertThat(entry.getTime()).isEqualTo(LocalTime.of(14, 32, 10));
        assertThat(entry.getIssueDate()).isEqualTo(LocalDateTime.of(2026, 2, 15, 14, 32, 10));
    }

    @Test
    void treatsMissingTimeAsStartOfDay() {
        final Entry entry = new Valuation();
        entry.setDate(LocalDate.of(2026, 2, 15));

        assertThat(entry.getIssueDate()).isEqualTo(LocalDateTime.of(2026, 2, 15, 0, 0));
    }

    @Test
    void handlesMissingIssueDate() {
        final Entry entry = new Valuation();
        entry.setIssueDate(null);

        assertThat(entry.getDate()).isNull();
        assertThat(entry.getTime()).isNull();
        assertThat(entry.getIssueDate()).isNull();
    }
}
