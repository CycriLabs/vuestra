package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary.IssuesCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.BulkDeleteIssuesProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.BulkUpdateIssuesProcess;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkDeleteIssuesDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkIssuesResultDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkUpdateIssuesDTO;

@RequiredArgsConstructor
@RequestScoped
public class IssuesCommandServiceImpl implements IssuesCommandService {
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<BulkIssuesResultDTO> bulkUpdate(
            final ProcessRequestDTO<BulkUpdateIssuesDTO> bulkUpdateRequest) {
        return processStarter.startProcess(BulkUpdateIssuesProcess.class, bulkUpdateRequest);
    }

    @Override
    public ProcessResponseDTO<BulkIssuesResultDTO> bulkDelete(
            final ProcessRequestDTO<BulkDeleteIssuesDTO> bulkDeleteRequest) {
        return processStarter.startProcess(BulkDeleteIssuesProcess.class, bulkDeleteRequest);
    }
}
