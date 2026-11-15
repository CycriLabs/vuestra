package com.cycrilabs.vuestra.batch.processing.core.executions.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import lombok.Getter;

/**
 * Business-level statistics of an execution, recorded by the job through its context. Stored by
 * JBeret as persistent user data of the step, so they survive with the technical history.
 */
@Getter
public class BatchJobStatistics implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * Number of failures kept with reference and message; further failures are only counted.
     */
    public static final int MAX_FAILED_ITEMS = 100;
    private static final int MAX_TEXT_LENGTH = 500;

    private long fetched;
    private long processed;
    private long failed;
    private long skipped;
    private final List<FailedItem> failedItems = new ArrayList<>();

    public synchronized void addFetched(final long count) {
        fetched += count;
    }

    public synchronized void addProcessed(final long count) {
        processed += count;
    }

    public synchronized void addSkipped(final long count) {
        skipped += count;
    }

    public synchronized void addFailed(final String reference, final String message) {
        failed++;
        if (failedItems.size() < MAX_FAILED_ITEMS) {
            failedItems.add(new FailedItem(truncate(reference), truncate(message)));
        }
    }

    public synchronized void addFailed(final long count) {
        failed += count;
    }

    /**
     * Whether failures were counted beyond the kept ones.
     */
    public synchronized boolean isFailedItemsTruncated() {
        return failed > failedItems.size();
    }

    /**
     * Whether the job recorded anything.
     */
    public synchronized boolean isEmpty() {
        return fetched == 0 && processed == 0 && failed == 0 && skipped == 0;
    }

    private static String truncate(final String text) {
        if (text == null || text.length() <= MAX_TEXT_LENGTH) {
            return text;
        }
        return text.substring(0, MAX_TEXT_LENGTH - 1) + "…";
    }

    /**
     * A business object that failed, e.g. {@code security AAPL} with the error message.
     */
    public record FailedItem(String reference, String message) implements Serializable {
    }
}
