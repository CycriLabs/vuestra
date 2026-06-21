package com.cycrilabs.vuestra.service.api.common;

import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * DTO for list responses. Contains the list of data and the meta information.
 *
 * @param <T> the type of the list.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class ListDTO<T> {
    /**
     * The list of data.
     */
    private List<T> data;

    /**
     * The meta information.
     */
    private ListMetaDTO meta;

    /**
     * Creates a new instance of {@link ListDTO}.
     *
     * @param data the list of data.
     * @param totalCount the total count of the list.
     */
    public ListDTO(final List<T> data, final Long totalCount) {
        this.data = data;
        this.meta = new ListMetaDTO(Long.valueOf(data.size()), totalCount, totalCount);
    }
}
