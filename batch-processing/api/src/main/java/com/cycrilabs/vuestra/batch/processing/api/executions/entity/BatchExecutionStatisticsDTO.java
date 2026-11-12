package com.cycrilabs.vuestra.batch.processing.api.executions.entity;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Business-level statistics a job recorded for an execution.
 */
@Getter
@Setter
@NoArgsConstructor
public class BatchExecutionStatisticsDTO {
    private long fetched;
    private long processed;
    private long failed;
    private long skipped;
    /**
     * The first failed business objects.
     */
    private List<BatchFailedItemDTO> failedItems = new ArrayList<>();
    /**
     * Whether more objects failed than are listed.
     */
    private boolean failedItemsTruncated;
}
