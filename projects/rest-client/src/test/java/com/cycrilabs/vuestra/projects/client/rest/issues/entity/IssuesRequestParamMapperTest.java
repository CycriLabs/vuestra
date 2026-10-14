package com.cycrilabs.vuestra.projects.client.rest.issues.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import jakarta.ws.rs.BadRequestException;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.jax.rs.ext.list.SortQueryParamDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuePriority;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueSortDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueSortField;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueType;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.service.api.common.SortOrder;

class IssuesRequestParamMapperTest {
    @Test
    void shouldMapFilters() {
        final UUID parent = UUID.randomUUID();
        final UUID project = UUID.randomUUID();
        final UUID state = UUID.randomUUID();
        final IssuesRequestParamDTO params = new IssuesRequestParamDTO();
        params.setParents(Set.of(parent));
        params.setProjects(Set.of(project));
        params.setWorkflowStates(Set.of(state));
        params.setAssignees(Set.of("alice"));
        params.setTypes(Set.of(IssueType.BUG));
        params.setPriorities(Set.of(IssuePriority.URGENT, IssuePriority.HIGH));

        final IssuesRequestDTO request = IssuesRequestParamMapper.toIssuesRequest(params);

        assertEquals(Set.of(parent), request.getParents());
        assertEquals(Set.of(project), request.getProjects());
        assertEquals(Set.of(state), request.getWorkflowStates());
        assertEquals(Set.of("alice"), request.getAssignees());
        assertEquals(Set.of(IssueType.BUG), request.getTypes());
        assertEquals(Set.of(IssuePriority.URGENT, IssuePriority.HIGH), request.getPriorities());
    }

    @Test
    void shouldMapPagingAndLegacySort() {
        final IssuesRequestParamDTO params = new IssuesRequestParamDTO();
        params.setTop(Integer.valueOf(10));
        params.setSkip(Integer.valueOf(20));
        params.setSort(Set.of(new SortQueryParamDTO("title", SortOrder.DESC)));

        final IssuesRequestDTO request = IssuesRequestParamMapper.toIssuesRequest(params);

        assertEquals(Integer.valueOf(10), request.getTop());
        assertEquals(Integer.valueOf(20), request.getSkip());
        assertEquals(1, request.getSort().size());
        assertEquals("title", request.getSort().iterator().next().getField());
        assertEquals(SortOrder.DESC, request.getSort().iterator().next().getOrder());
    }

    @Test
    void shouldLeaveNewFiltersUnsetWhenAbsent() {
        final IssuesRequestDTO request =
                IssuesRequestParamMapper.toIssuesRequest(new IssuesRequestParamDTO());

        assertNull(request.getWorkflowStates());
        assertNull(request.getAssignees());
        assertNull(request.getTypes());
        assertNull(request.getPriorities());
        assertTrue(request.getOrderBy().isEmpty());
    }

    @Test
    void shouldParseSortFieldsInOrder() {
        final List<IssueSortDTO> sorts =
                IssuesRequestParamMapper.toIssueSorts(List.of("priority,-dueDate"));

        assertSorts(List.of(IssueSortField.PRIORITY, IssueSortField.DUE_DATE),
                List.of(SortOrder.ASC, SortOrder.DESC), sorts);
    }

    @Test
    void shouldParseRepeatedSortParameters() {
        final List<IssueSortDTO> sorts = IssuesRequestParamMapper.toIssueSorts(
                List.of("-workflowState", " businessId , ", "created"));

        assertSorts(List.of(IssueSortField.WORKFLOW_STATE, IssueSortField.BUSINESS_ID,
                        IssueSortField.CREATED),
                List.of(SortOrder.DESC, SortOrder.ASC, SortOrder.ASC), sorts);
    }

    @Test
    void shouldReturnNoSortsWithoutParameters() {
        assertTrue(IssuesRequestParamMapper.toIssueSorts(null).isEmpty());
        assertTrue(IssuesRequestParamMapper.toIssueSorts(List.of("", " , ")).isEmpty());
    }

    @Test
    void shouldRejectUnsupportedSortField() {
        final BadRequestException exception = assertThrows(BadRequestException.class,
                () -> IssuesRequestParamMapper.toIssueSorts(List.of("priority,-description")));

        assertTrue(exception.getMessage().contains("\"description\""));
    }

    private static void assertSorts(final List<IssueSortField> fields,
            final List<SortOrder> orders, final List<IssueSortDTO> sorts) {
        assertEquals(fields, sorts.stream().map(IssueSortDTO::getField).toList());
        assertEquals(orders, sorts.stream().map(IssueSortDTO::getOrder).toList());
    }
}
