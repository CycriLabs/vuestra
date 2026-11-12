package com.cycrilabs.vuestra.batch.processing.core.executions.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class BatchJobStatisticsTest {
    @Test
    void keepsTheFirstFailedItems() {
        final BatchJobStatistics statistics = new BatchJobStatistics();
        for (int i = 0; i <= BatchJobStatistics.MAX_FAILED_ITEMS; i++) {
            statistics.addFailed("item " + i, "failed");
        }

        assertThat(statistics.getFailed()).isEqualTo(BatchJobStatistics.MAX_FAILED_ITEMS + 1);
        assertThat(statistics.getFailedItems()).hasSize(BatchJobStatistics.MAX_FAILED_ITEMS);
        assertThat(statistics.isFailedItemsTruncated()).isTrue();
    }

    @Test
    void countsFailuresWithoutItems() {
        final BatchJobStatistics statistics = new BatchJobStatistics();
        statistics.addFailed("security AAPL", "No quote");
        statistics.addFailed(4);

        assertThat(statistics.getFailed()).isEqualTo(5);
        assertThat(statistics.getFailedItems()).hasSize(1);
        assertThat(statistics.isFailedItemsTruncated()).isTrue();
        assertThat(statistics.isEmpty()).isFalse();
    }
}
