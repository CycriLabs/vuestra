package com.cycrilabs.vuestra.projects.core.issues.boundary;

import java.text.MessageFormat;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.projects.core.issues.entity.Issue;
import com.cycrilabs.vuestra.projects.core.issues.entity.IssueRelationship;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@RequestScoped
public class IssueRelationshipRepository {
    private final IssuesRepository issuesRepository;

    @Inject
    @PersistenceUnit("projects")
    EntityManager entityManager;

    public void persist(@NotNull final IssueRelationship relationship) {
        entityManager.persist(relationship);
    }

    @NotNull
    public List<IssueRelationship> findByIssue(@NotNull final String projectSlug,
            @NotNull final String businessId) throws DataNotFoundException {
        final Issue issue = issuesRepository.findOne(projectSlug, businessId);

        return entityManager.createQuery(
                        "SELECT r FROM IssueRelationship r " +
                                "WHERE r.sourceIssue.id = :issueId OR r.targetIssue.id = :issueId " +
                                "ORDER BY r.created DESC",
                        IssueRelationship.class)
                .setParameter("issueId", issue.getId())
                .getResultList();
    }

    @NotNull
    public IssueRelationship findById(@NotNull final UUID id) throws DataNotFoundException {
        try {
            final IssueRelationship relationship = entityManager.find(IssueRelationship.class, id);
            if (relationship == null) {
                throw new DataNotFoundException(
                        MessageFormat.format("Relationship with ID \"{0}\" not found.", id));
            }
            return relationship;
        } catch (final NoResultException e) {
            throw new DataNotFoundException(
                    MessageFormat.format("Relationship with ID \"{0}\" not found.", id));
        }
    }

    public IssueRelationship findRelationship(@NotNull final IssueRelationship relationship)
            throws DataNotFoundException {
        try {
            return entityManager.createQuery(
                            "SELECT r FROM IssueRelationship r " +
                                    "WHERE r.sourceIssue.id = :sourceIssueId " +
                                    "AND r.targetIssue.id = :targetIssueId " +
                                    "AND r.type = :type",
                            IssueRelationship.class)
                    .setParameter("sourceIssueId", relationship.getSourceIssue().getId())
                    .setParameter("targetIssueId", relationship.getTargetIssue().getId())
                    .setParameter("type", relationship.getType())
                    .getSingleResult();
        } catch (final NoResultException e) {
            return null;
        }
    }

    public void delete(@NotNull final IssueRelationship relationship) {
        entityManager.remove(relationship);
    }
}
