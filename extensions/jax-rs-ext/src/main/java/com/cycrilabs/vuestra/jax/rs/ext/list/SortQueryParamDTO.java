package com.cycrilabs.vuestra.jax.rs.ext.list;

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
public class SortQueryParamDTO {
    /**
     * The field to sort by.
     */
    private String field;
    /**
     * The sort order.
     */
    private SortOrder order;

    /**
     * Creates a new instance from a string in the format "field,asc". If the sort order is not
     * specified, it defaults
     * to ascending.
     *
     * @param sort the sort string
     * @return the new instance
     */
    public static SortQueryParamDTO fromString(final String sort) {
        final String[] split = sort.split(",");
        if (split.length == 2) {
            return new SortQueryParamDTO(split[0], SortOrder.valueOf(split[1].toUpperCase()));
        } else {
            return new SortQueryParamDTO(split[0], SortOrder.ASC);
        }
    }

    /**
     * Returns true if the sort order is ascending.
     *
     * @return true if the sort order is ascending
     */
    public boolean isAscending() {
        return SortOrder.ASC == order;
    }

    /**
     * Converts an instance of this class to a string in the format "field,asc".
     *
     * @return the string representation of the instance
     */
    @Override
    public String toString() {
        return field + "," + order.name();
    }
}
