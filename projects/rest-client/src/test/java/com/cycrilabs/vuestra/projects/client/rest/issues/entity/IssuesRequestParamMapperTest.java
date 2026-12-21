package com.cycrilabs.vuestra.projects.client.rest.issues.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.jax.rs.ext.list.SortQueryParamDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuePriority;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueType;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowStateCategory;
import com.cycrilabs.vuestra.service.api.common.SortOrder;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;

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
        params.setSearch("VUE-1");

        final IssuesRequestDTO request = IssuesRequestParamMapper.toIssuesRequest(params);

        assertEquals(Set.of(parent), request.getParents());
        assertEquals(Set.of(project), request.getProjects());
        assertEquals(Set.of(state), request.getWorkflowStates());
        assertEquals(Set.of("alice"), request.getAssignees());
        assertEquals(Set.of(IssueType.BUG), request.getTypes());
        assertEquals(Set.of(IssuePriority.URGENT, IssuePriority.HIGH), request.getPriorities());
        assertEquals("VUE-1", request.getSearch());
    }

    @Test
    void shouldMapSprintFilters() {
        final UUID sprint = UUID.randomUUID();
        final IssuesRequestParamDTO params = new IssuesRequestParamDTO();
        params.setSprints(Set.of(sprint));
        params.setBacklog(Boolean.TRUE);
        params.setCategories(Set.of(WorkflowStateCategory.TODO,
                WorkflowStateCategory.IN_PROGRESS));

        final IssuesRequestDTO request = IssuesRequestParamMapper.toIssuesRequest(params);

        assertEquals(Set.of(sprint), request.getSprints());
        assertEquals(Boolean.TRUE, request.getBacklog());
        assertEquals(Set.of(WorkflowStateCategory.TODO, WorkflowStateCategory.IN_PROGRESS),
                request.getCategories());
    }

    @Test
    void shouldMapPagingAndLegacySort() {
        final IssuesRequestParamDTO params = new IssuesRequestParamDTO();
        params.setTop(Integer.valueOf(10));
        params.setSkip(Integer.valueOf(20));
        params.setSort(List.of(new SortQueryParamDTO("title", SortOrder.DESC)));

        final IssuesRequestDTO request = IssuesRequestParamMapper.toIssuesRequest(params);

        assertEquals(Integer.valueOf(10), request.getTop());
        assertEquals(Integer.valueOf(20), request.getSkip());
        assertEquals(1, request.getSort().size());
        assertEquals("title", request.getSort().iterator().next().getField());
        assertEquals(SortOrder.DESC, request.getSort().iterator().next().getOrder());
    }

    @Test
    void shouldKeepSortOrderOfMultipleFields() {
        final IssuesRequestParamDTO params = new IssuesRequestParamDTO();
        params.setSort(List.of(new SortQueryParamDTO("priority", SortOrder.ASC),
                new SortQueryParamDTO("dueDate", SortOrder.DESC),
                new SortQueryParamDTO("title", SortOrder.ASC)));

        final IssuesRequestDTO request = IssuesRequestParamMapper.toIssuesRequest(params);

        assertEquals(List.of("priority", "dueDate", "title"),
                request.getSort().stream().map(SortRequestDTO::getField).toList());
        assertEquals(List.of(SortOrder.ASC, SortOrder.DESC, SortOrder.ASC),
                request.getSort().stream().map(SortRequestDTO::getOrder).toList());
    }

    @Test
    void shouldLeaveNewFiltersUnsetWhenAbsent() {
        final IssuesRequestDTO request =
                IssuesRequestParamMapper.toIssuesRequest(new IssuesRequestParamDTO());

        assertNull(request.getWorkflowStates());
        assertNull(request.getAssignees());
        assertNull(request.getTypes());
        assertNull(request.getPriorities());
        assertNull(request.getSprints());
        assertNull(request.getBacklog());
        assertNull(request.getCategories());
        assertNull(request.getSearch());
    }
}
