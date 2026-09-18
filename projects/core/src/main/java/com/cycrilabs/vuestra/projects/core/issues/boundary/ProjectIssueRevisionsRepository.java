package com.cycrilabs.vuestra.projects.core.issues.boundary;

import java.util.List;
import java.util.stream.Stream;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;

import com.cycrilabs.vuestra.projects.core.issues.entity.Issue;
import com.cycrilabs.vuestra.projects.core.issues.entity.IssueRevision;
import com.cycrilabs.vuestra.projects.core.issues.entity.RevisionInfo;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@RequestScoped
public class ProjectIssueRevisionsRepository {
    private final IssuesRepository issuesRepository;

    @Inject
    @PersistenceUnit("projects")
    EntityManager em;

    @NotNull
    public Stream<IssueRevision> read(@NotNull final String projectSlug,
            @NotNull final String businessId)
            throws DataNotFoundException {
        final Issue issue = issuesRepository.findOne(projectSlug, businessId);
        return read(issue);
    }

    private Stream<IssueRevision> read(final Issue issue) {
        final AuditReader auditReader = AuditReaderFactory.get(em);
        final List<Object[]> resultList = auditReader.createQuery()
                .forRevisionsOfEntity(Issue.class, false, true)
                .add(AuditEntity.id().eq(issue.getId()))
                .getResultList();
        return resultList.stream()
                .map(this::toIssueRevision);
    }

    private IssueRevision toIssueRevision(final Object[] revisionObjects) {
        final IssueRevision issueRevision = new IssueRevision();
        issueRevision.setIssue((Issue) revisionObjects[0]);
        issueRevision.setRevisionInfo((RevisionInfo) revisionObjects[1]);
        issueRevision.setRevisionType((RevisionType) revisionObjects[2]);
        return issueRevision;
    }
}
