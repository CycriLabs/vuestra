package com.cycrilabs.vuestra.jax.rs.ext.list;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * DTO for the query parameters of a list request. Contains the number of items to return and the
 * number of items to skip to reflect the paging.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class ListRequestParamDTO {
    /**
     * The number of items to return.
     */
    @QueryParam("$top")
    @DefaultValue("100")
    @Positive
    @Builder.Default
    private Integer top = Integer.valueOf(100);

    /**
     * The number of items to skip.
     */
    @QueryParam("$skip")
    @DefaultValue("0")
    @PositiveOrZero
    @Builder.Default
    private Integer skip = Integer.valueOf(0);

    /**
     * The sort field and order. The format is "field1 asc". The parameter can be repeated to sort
     * by multiple fields.
     * For example, the URL <a href="http://localhost:8080/api/comments?$sort=field1,asc&$sort=field2,desc"></a>
     * will sort by field1 in ascending order and field2 in descending
     * order. The sort order can be omitted, in which case it defaults to ascending.
     */
    @QueryParam("$sort")
    @Builder.Default
    private List<SortQueryParamDTO> sort = new ArrayList<>();
}
