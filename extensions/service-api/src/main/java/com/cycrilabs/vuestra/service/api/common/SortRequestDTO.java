package com.cycrilabs.vuestra.service.api.common;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Represents a sort query parameter in the format "field,asc" as a DTO.
 */
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
public class SortRequestDTO {
    /**
     * The field to sort by.
     */
    private String field;
    /**
     * The sort order.
     */
    private SortOrder order;

    /**
     * Returns true if the sort order is ascending.
     *
     * @return true if the sort order is ascending
     */
    public boolean isAscending() {
        return SortOrder.ASC == order;
    }
}
