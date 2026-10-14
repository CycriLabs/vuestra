package com.cycrilabs.vuestra.projects.client.rest.issues.entity;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import jakarta.ws.rs.BadRequestException;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueSortDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueSortField;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.service.api.common.SortOrder;

/**
 * Maps the query parameters of an issue list request ({@link IssuesRequestParamDTO}) to the
 * service level request DTO ({@link IssuesRequestDTO}).
 */
public final class IssuesRequestParamMapper {
    private static final String DESCENDING_PREFIX = "-";

    private IssuesRequestParamMapper() {
    }

    /**
     * Maps the paging, sorting and filter parameters to a new {@link IssuesRequestDTO}.
     *
     * @param requestParams the query parameters of the issue list request
     * @return the mapped issues request
     * @throws BadRequestException if the sort parameter contains an unsupported field
     */
    public static IssuesRequestDTO toIssuesRequest(final IssuesRequestParamDTO requestParams) {
        if (requestParams == null) {
            return IssuesRequestDTO.builder().build();
        }
        return ListRequestParamMapper.apply(IssuesRequestDTO.builder(), requestParams)
                .parents(requestParams.getParents())
                .projects(requestParams.getProjects())
                .workflowStates(requestParams.getWorkflowStates())
                .assignees(requestParams.getAssignees())
                .types(requestParams.getTypes())
                .priorities(requestParams.getPriorities())
                .orderBy(toIssueSorts(requestParams.getOrderBy()))
                .build();
    }

    /**
     * Parses the sort parameters in the format {@code priority,-dueDate}. A field prefixed with
     * {@code -} is sorted in descending order, otherwise in ascending order.
     *
     * @param orderBy the sort parameters, each containing one or more comma separated fields
     * @return the parsed sort criteria in the given order, never {@code null}
     * @throws BadRequestException if a field is not supported
     */
    public static List<IssueSortDTO> toIssueSorts(final List<String> orderBy) {
        if (orderBy == null) {
            return List.of();
        }
        return orderBy.stream()
                .filter(Objects::nonNull)
                .flatMap(param -> Arrays.stream(param.split(",")))
                .map(String::trim)
                .filter(field -> !field.isEmpty())
                .map(IssuesRequestParamMapper::toIssueSort)
                .toList();
    }

    private static IssueSortDTO toIssueSort(final String param) {
        final boolean descending = param.startsWith(DESCENDING_PREFIX);
        final String fieldName = descending ? param.substring(DESCENDING_PREFIX.length()) : param;
        final IssueSortField field = IssueSortField.fromFieldName(fieldName)
                .orElseThrow(() -> new BadRequestException(
                        "Unsupported sort field \"" + fieldName + "\". Supported fields: "
                                + Arrays.stream(IssueSortField.values())
                                .map(IssueSortField::getFieldName)
                                .collect(Collectors.joining(", "))));
        return IssueSortDTO.builder()
                .field(field)
                .order(descending ? SortOrder.DESC : SortOrder.ASC)
                .build();
    }
}
