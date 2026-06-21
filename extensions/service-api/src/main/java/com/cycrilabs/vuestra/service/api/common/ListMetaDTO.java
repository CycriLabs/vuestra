package com.cycrilabs.vuestra.service.api.common;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * DTO for the meta information of a list response.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class ListMetaDTO {
    /**
     * The count of the list.
     */
    private Long count;
    /**
     * The count of the list after filtering.
     */
    private Long filterCount;
    /**
     * The total count of the list.
     */
    private Long totalCount;

    /**
     * Creates a new instance of {@link ListMetaDTO}.
     *
     * @param count the count of the list.
     * @param filterCount the count of the list after filtering.
     * @param totalCount the total count of the list.
     */
    public ListMetaDTO(final Long count, final Long filterCount, final Long totalCount) {
        this.count = count;
        this.filterCount = filterCount;
        this.totalCount = totalCount;
    }
}
