package com.cycrilabs.vuestra.projects.api.issues.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.SortOrder;

/**
 * A single sort criterion of an issue list.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IssueSortDTO {
    /**
     * The field to sort by.
     */
    private IssueSortField field;
    /**
     * The sort order.
     */
    private SortOrder order;
}
