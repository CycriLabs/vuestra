package com.cycrilabs.vuestra.projects.core.issues.boundary;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import org.hibernate.jpa.HibernatePersistenceConfiguration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.projects.api.issues.entity.IssuePriority;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueSortDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueSortField;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueType;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectState;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectType;
import com.cycrilabs.vuestra.projects.core.issues.entity.Issue;
import com.cycrilabs.vuestra.projects.core.issues.entity.IssueRelationship;
import com.cycrilabs.vuestra.projects.core.milestones.entity.Milestone;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowTransition;
import com.cycrilabs.vuestra.service.api.common.SortOrder;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;

/**
 * Runs the issue queries against an in-memory H2 database.
 */
class IssuesRepositoryTest {
    private static EntityManagerFactory entityManagerFactory;

    private EntityManager entityManager;
    private IssuesRepository repository;

    private WorkflowState open;
    private WorkflowState inProgress;
    private WorkflowState done;

    @BeforeAll
    static void createEntityManagerFactory() {
        entityManagerFactory = new HibernatePersistenceConfiguration("projects-test")
                .managedClasses(Project.class, Milestone.class, Issue.class,
                        IssueRelationship.class, Workflow.class, WorkflowState.class,
                        WorkflowTransition.class)
                .jdbcUrl("jdbc:h2:mem:issues-repository-test;DB_CLOSE_DELAY=-1")
                .property("hibernate.integration.envers.enabled", "false")
                .property("jakarta.persistence.schema-generation.database.action",
                        "drop-and-create")
                .createEntityManagerFactory();
    }

    @AfterAll
    static void closeEntityManagerFactory() {
        entityManagerFactory.close();
    }

    @BeforeEach
    void setUp() {
        entityManager = entityManagerFactory.createEntityManager();
        entityManager.getTransaction().begin();
        repository = new IssuesRepository(null, null);
        repository.entityManager = entityManager;

        final Workflow workflow = new Workflow();
        workflow.setName("Kanban");
        open = state(workflow, "Open", 0);
        inProgress = state(workflow, "In progress", 1);
        done = state(workflow, "Done", 2);
        entityManager.persist(workflow);

        final Project project = new Project();
        project.setTitle("Project");
        project.setSlug("project");
        project.setState(ProjectState.ACTIVE);
        project.setType(ProjectType.SOFTWARE);
        project.setWorkflow(workflow);
        entityManager.persist(project);

        issue(project, "P-1", IssueType.BUG, IssuePriority.LOW, done, "alice", 3);
        issue(project, "P-2", IssueType.FEATURE, IssuePriority.URGENT, open, "bob", 1);
        issue(project, "P-3", IssueType.STORY, IssuePriority.NORMAL, inProgress, null, 2);
        issue(project, "P-4", IssueType.BUG, IssuePriority.HIGH, open, "alice", 1);
        issue(project, "P-5", IssueType.EPIC, IssuePriority.URGENT, inProgress, "carol", 2);
        final Issue deleted =
                issue(project, "P-6", IssueType.BUG, IssuePriority.URGENT, open, "alice", 1);
        deleted.setDeleted(true);
        entityManager.flush();
        entityManager.clear();
    }

    @AfterEach
    void tearDown() {
        entityManager.getTransaction().rollback();
        entityManager.close();
    }

    @Test
    void shouldReturnAllIssuesWithoutFilters() {
        final IssuesRequestDTO request = IssuesRequestDTO.builder().build();

        assertEquals(Set.of("P-1", "P-2", "P-3", "P-4", "P-5"), findBusinessIdSet(request));
        assertEquals(5L, repository.countByFilter(request));
    }

    @Test
    void shouldFilterByWorkflowStates() {
        final IssuesRequestDTO request = IssuesRequestDTO.builder()
                .workflowStates(Set.of(open.getId(), done.getId()))
                .build();

        assertEquals(Set.of("P-1", "P-2", "P-4"), findBusinessIdSet(request));
        assertEquals(3L, repository.countByFilter(request));
    }

    @Test
    void shouldFilterByAssignees() {
        final IssuesRequestDTO request = IssuesRequestDTO.builder()
                .assignees(Set.of("alice", "carol"))
                .build();

        assertEquals(Set.of("P-1", "P-4", "P-5"), findBusinessIdSet(request));
        assertEquals(3L, repository.countByFilter(request));
    }

    @Test
    void shouldFilterByTypes() {
        final IssuesRequestDTO request = IssuesRequestDTO.builder()
                .types(Set.of(IssueType.BUG, IssueType.EPIC))
                .build();

        assertEquals(Set.of("P-1", "P-4", "P-5"), findBusinessIdSet(request));
        assertEquals(3L, repository.countByFilter(request));
    }

    @Test
    void shouldFilterByPriorities() {
        final IssuesRequestDTO request = IssuesRequestDTO.builder()
                .priorities(Set.of(IssuePriority.URGENT))
                .build();

        assertEquals(Set.of("P-2", "P-5"), findBusinessIdSet(request));
        assertEquals(2L, repository.countByFilter(request));
    }

    @Test
    void shouldCombineFilters() {
        final IssuesRequestDTO request = IssuesRequestDTO.builder()
                .workflowStates(Set.of(open.getId(), inProgress.getId()))
                .assignees(Set.of("alice", "bob", "carol"))
                .types(Set.of(IssueType.BUG, IssueType.FEATURE, IssueType.EPIC))
                .priorities(Set.of(IssuePriority.URGENT, IssuePriority.HIGH))
                .build();

        assertEquals(Set.of("P-2", "P-4", "P-5"), findBusinessIdSet(request));
        assertEquals(3L, repository.countByFilter(request));
    }

    @Test
    void shouldFilterWithinProject() {
        final IssuesRequestDTO request = IssuesRequestDTO.builder()
                .priorities(Set.of(IssuePriority.URGENT))
                .build();

        assertEquals(Set.of("P-2", "P-5"), Set.copyOf(repository.findByFilter("project", request)
                .map(Issue::getBusinessId)
                .toList()));
        assertEquals(0L, repository.countByFilter("other-project", request));
    }

    @Test
    void shouldSortByPriorityInDeclarationOrderThenDueDateDescending() {
        final IssuesRequestDTO request = IssuesRequestDTO.builder()
                .orderBy(List.of(sort(IssueSortField.PRIORITY, SortOrder.ASC),
                        sort(IssueSortField.DUE_DATE, SortOrder.DESC)))
                .build();

        assertEquals(List.of("P-5", "P-2", "P-4", "P-3", "P-1"), findBusinessIds(request));
    }

    @Test
    void shouldSortByPriorityDescending() {
        final IssuesRequestDTO request = IssuesRequestDTO.builder()
                .orderBy(List.of(sort(IssueSortField.PRIORITY, SortOrder.DESC),
                        sort(IssueSortField.BUSINESS_ID, SortOrder.ASC)))
                .build();

        assertEquals(List.of("P-1", "P-3", "P-4", "P-2", "P-5"), findBusinessIds(request));
    }

    @Test
    void shouldSortByWorkflowStatePosition() {
        final IssuesRequestDTO request = IssuesRequestDTO.builder()
                .orderBy(List.of(sort(IssueSortField.WORKFLOW_STATE, SortOrder.ASC),
                        sort(IssueSortField.BUSINESS_ID, SortOrder.DESC)))
                .build();

        assertEquals(List.of("P-4", "P-2", "P-5", "P-3", "P-1"), findBusinessIds(request));
    }

    @Test
    void shouldSortByTypeInDeclarationOrder() {
        final IssuesRequestDTO request = IssuesRequestDTO.builder()
                .orderBy(List.of(sort(IssueSortField.TYPE, SortOrder.ASC),
                        sort(IssueSortField.BUSINESS_ID, SortOrder.ASC)))
                .build();

        assertEquals(List.of("P-2", "P-1", "P-4", "P-3", "P-5"), findBusinessIds(request));
    }

    @Test
    void shouldPreferOrderByOverLegacySort() {
        final IssuesRequestDTO request = IssuesRequestDTO.builder()
                .sort(Set.of(new SortRequestDTO("businessId", SortOrder.DESC)))
                .orderBy(List.of(sort(IssueSortField.BUSINESS_ID, SortOrder.ASC)))
                .build();

        assertEquals(List.of("P-1", "P-2", "P-3", "P-4", "P-5"), findBusinessIds(request));
    }

    @Test
    void shouldKeepLegacySortWithoutOrderBy() {
        final IssuesRequestDTO request = IssuesRequestDTO.builder()
                .sort(Set.of(new SortRequestDTO("businessId", SortOrder.DESC)))
                .build();

        assertEquals(List.of("P-5", "P-4", "P-3", "P-2", "P-1"), findBusinessIds(request));
    }

    @Test
    void shouldPageSortedResults() {
        final IssuesRequestDTO request = IssuesRequestDTO.builder()
                .orderBy(List.of(sort(IssueSortField.BUSINESS_ID, SortOrder.ASC)))
                .skip(Integer.valueOf(1))
                .top(Integer.valueOf(2))
                .build();

        assertEquals(List.of("P-2", "P-3"), findBusinessIds(request));
    }

    private List<String> findBusinessIds(final IssuesRequestDTO request) {
        return repository.findByFilter(request).map(Issue::getBusinessId).toList();
    }

    private Set<String> findBusinessIdSet(final IssuesRequestDTO request) {
        return Set.copyOf(findBusinessIds(request));
    }

    private static IssueSortDTO sort(final IssueSortField field, final SortOrder order) {
        return IssueSortDTO.builder().field(field).order(order).build();
    }

    private static WorkflowState state(final Workflow workflow, final String name,
            final int position) {
        final WorkflowState state = new WorkflowState();
        state.setName(name);
        state.setPosition(Integer.valueOf(position));
        workflow.addState(state);
        return state;
    }

    private Issue issue(final Project project, final String businessId, final IssueType type,
            final IssuePriority priority, final WorkflowState state, final String assignee,
            final int dueInDays) {
        final Issue issue = new Issue();
        issue.setTitle(businessId);
        issue.setBusinessId(businessId);
        issue.setType(type);
        issue.setPriority(priority);
        issue.setWorkflowState(state);
        issue.setAssignee(assignee);
        issue.setDueDate(LocalDateTime.of(2026, 1, 1, 0, 0).plusDays(dueInDays));
        project.addIssue(issue);
        entityManager.persist(issue);
        return issue;
    }
}
