package com.cycrilabs.vuestra.projects.core.issues.control;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.projects.api.issues.boundary.IssueRelationshipsService;
import com.cycrilabs.vuestra.projects.api.issues.entity.CreateIssueRelationshipDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueRelationshipDTO;
import com.cycrilabs.vuestra.projects.core.issues.boundary.IssueRelationshipRepository;
import com.cycrilabs.vuestra.projects.core.issues.boundary.IssuesRepository;
import com.cycrilabs.vuestra.projects.core.issues.entity.Issue;
import com.cycrilabs.vuestra.projects.core.issues.entity.IssueRelationship;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class IssueRelationshipsServiceImpl implements IssueRelationshipsService {
    private final IssueRelationshipRepository repository;
    private final IssuesRepository issuesRepository;
    private final IssueRelationshipMapper mapper;

    @Transactional
    @Override
    public IssueRelationshipDTO create(@NotNull final String projectSlug,
            @NotNull final String businessId,
            @NotNull final CreateIssueRelationshipDTO relationshipDTO
    ) {
        try {
            final Issue sourceIssue = issuesRepository.findOne(projectSlug, businessId);
            final Issue targetIssue = issuesRepository.findById(relationshipDTO.getTargetIssueId());

            final IssueRelationship relationship = new IssueRelationship();
            relationship.setType(relationshipDTO.getType());
            relationship.setSourceIssue(sourceIssue);
            relationship.setTargetIssue(targetIssue);

            final IssueRelationship existing = repository.findRelationship(relationship);
            if (existing != null) {
                throw new BadRequestException("Relationship already exists");
            }

            repository.persist(relationship);
            return mapper.toDTO(relationship);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage(), e);
        }
    }

    @Transactional
    @Override
    public ListDTO<IssueRelationshipDTO> read(@NotNull final String projectSlug,
            @NotNull final String businessId) {
        try {
            final List<IssueRelationshipDTO> relationships =
                    repository.findByIssue(projectSlug, businessId)
                            .stream()
                            .map(mapper::toDTO)
                            .toList();
            // the relationships list currently contains the requested issue as both source and target issue
            // we move all target issues that match the requested issues to source as well and switch
            // the relation type to its inverse
            relationships.forEach(relationShip -> {
                if (relationShip.getTargetIssue().getBusinessId().equals(businessId)) {
                    final IssueDTO temp = relationShip.getSourceIssue();
                    relationShip.setSourceIssue(relationShip.getTargetIssue());
                    relationShip.setTargetIssue(temp);
                    relationShip.setType(relationShip.getType().getInverse());
                }
            });
            return new ListDTO<>(relationships, Long.valueOf(relationships.size()));
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage(), e);
        }
    }

    @Transactional
    @Override
    public void delete(@NotNull final String projectSlug, @NotNull final String businessId,
            @NotNull final UUID relationshipId) {
        try {
            final IssueRelationship relationship = repository.findById(relationshipId);

            // Verify that the relationship belongs to the specified issue
            final Issue issue = issuesRepository.findOne(projectSlug, businessId);
            if (!relationship.getSourceIssue().getId().equals(issue.getId()) &&
                    !relationship.getTargetIssue().getId().equals(issue.getId())) {
                throw new NotFoundException("Relationship does not belong to the specified issue");
            }

            repository.delete(relationship);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage(), e);
        }
    }
}
