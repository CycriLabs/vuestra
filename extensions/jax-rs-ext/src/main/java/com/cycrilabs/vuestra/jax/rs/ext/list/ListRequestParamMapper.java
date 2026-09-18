package com.cycrilabs.vuestra.jax.rs.ext.list;

import java.util.Set;
import java.util.stream.Collectors;

import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;

/**
 * Maps the query parameters of a list request ({@link ListRequestParamDTO}) to the service level
 * request DTOs ({@link PageRequestDTO}).
 */
public final class ListRequestParamMapper {
    private ListRequestParamMapper() {
    }

    /**
     * Maps the paging and sorting parameters to a new {@link PageRequestDTO}.
     *
     * @param requestParams the query parameters of the list request
     * @return the mapped page request
     */
    public static PageRequestDTO toPageRequest(final ListRequestParamDTO requestParams) {
        return apply(PageRequestDTO.builder(), requestParams).build();
    }

    /**
     * Applies the paging and sorting parameters to the given builder. This allows to reuse the
     * mapping for request DTOs extending {@link PageRequestDTO}, e.g.
     * <pre>{@code
     * ListRequestParamMapper.apply(ProjectsRequestDTO.builder(), requestParams)
     *         .title(requestParams.getTitle())
     *         .build();
     * }</pre>
     *
     * @param builder the builder of the request DTO to apply the parameters to
     * @param requestParams the query parameters of the list request
     * @param <B> the type of the builder
     * @return the given builder for further chaining
     */
    public static <B extends PageRequestDTO.PageRequestDTOBuilder<?, ?>> B apply(final B builder,
            final ListRequestParamDTO requestParams) {
        if (requestParams == null) {
            return builder;
        }
        builder.top(requestParams.getTop())
                .skip(requestParams.getSkip())
                .sort(toSortRequests(requestParams.getSort()));
        return builder;
    }

    /**
     * Maps the sort query parameters to the service level sort request DTOs.
     *
     * @param sort the sort query parameters
     * @return the mapped sort request DTOs, never {@code null}
     */
    public static Set<SortRequestDTO> toSortRequests(final Set<SortQueryParamDTO> sort) {
        if (sort == null) {
            return Set.of();
        }
        return sort.stream()
                .map(entry -> SortRequestDTO.builder()
                        .field(entry.getField())
                        .order(entry.getOrder())
                        .build())
                .collect(Collectors.toSet());
    }
}
