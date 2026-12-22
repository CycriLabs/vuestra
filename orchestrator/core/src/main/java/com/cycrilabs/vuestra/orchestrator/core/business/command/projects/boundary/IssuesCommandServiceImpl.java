package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary.IssuesCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.BulkDeleteIssuesProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.BulkUpdateIssuesProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.WithheldIssues;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAccess;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkDeleteIssuesDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkIssuesResultDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkUpdateIssuesDTO;

/**
 * Bulk changes of issues. Issues whose project the current user may not change are withheld from
 * the process, see {@link WithheldIssues}.
 */
@RequiredArgsConstructor
@RequestScoped
public class IssuesCommandServiceImpl implements IssuesCommandService {
    private final ProcessStarter processStarter;
    private final ProjectAccess projectAccess;

    @Override
    public ProcessResponseDTO<BulkIssuesResultDTO> bulkUpdate(
            final ProcessRequestDTO<BulkUpdateIssuesDTO> bulkUpdateRequest) {
        final BulkUpdateIssuesDTO payload = bulkUpdateRequest.getData();
        if (payload == null || payload.getIssueIds() == null || payload.getIssueIds().isEmpty()) {
            return processStarter.startProcess(BulkUpdateIssuesProcess.class, bulkUpdateRequest);
        }
        final WithheldIssues issues = withhold(payload.getIssueIds());
        payload.setIssueIds(issues.allowed());
        return issues.report(issues.allowed().isEmpty() ? null
                             : processStarter.startProcess(BulkUpdateIssuesProcess.class,
                                     bulkUpdateRequest));
    }

    @Override
    public ProcessResponseDTO<BulkIssuesResultDTO> bulkDelete(
            final ProcessRequestDTO<BulkDeleteIssuesDTO> bulkDeleteRequest) {
        final BulkDeleteIssuesDTO payload = bulkDeleteRequest.getData();
        if (payload == null || payload.getIssueIds() == null || payload.getIssueIds().isEmpty()) {
            return processStarter.startProcess(BulkDeleteIssuesProcess.class, bulkDeleteRequest);
        }
        final WithheldIssues issues = withhold(payload.getIssueIds());
        payload.setIssueIds(issues.allowed());
        return issues.report(issues.allowed().isEmpty() ? null
                             : processStarter.startProcess(BulkDeleteIssuesProcess.class,
                                     bulkDeleteRequest));
    }

    private WithheldIssues withhold(final List<UUID> issueIds) {
        return WithheldIssues.of(issueIds, projectAccess.filterIssues(issueIds, Permission.WRITE));
    }
}
