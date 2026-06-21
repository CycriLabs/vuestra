package com.cycrilabs.vuestra.orchestrator.web.business.command.projects.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary.IssuesCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.IssuesCommandResource;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkDeleteIssuesDTO;

@RequiredArgsConstructor
@RequestScoped
public class IssuesCommandResourceImpl implements IssuesCommandResource {
    private final IssuesCommandService service;

    @Override
    public ProcessResponseDTO<String> bulkDelete(
            final ProcessRequestDTO<BulkDeleteIssuesDTO> bulkDeleteRequest) {
        return service.bulkDelete(bulkDeleteRequest);
    }
}
