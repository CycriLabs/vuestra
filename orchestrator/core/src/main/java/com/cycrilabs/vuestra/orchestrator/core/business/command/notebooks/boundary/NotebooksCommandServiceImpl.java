package com.cycrilabs.vuestra.orchestrator.core.business.command.notebooks.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.notes.api.notebooks.entity.CreateNotebookDTO;
import com.cycrilabs.vuestra.notes.api.notebooks.entity.NotebookDTO;
import com.cycrilabs.vuestra.notes.api.notebooks.entity.UpdateNotebookDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.notebooks.boundary.NotebooksCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.notebooks.control.CreateNotebookProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.notebooks.control.DeleteNotebookProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.notebooks.control.UpdateNotebookProcess;

@RequiredArgsConstructor
@RequestScoped
public class NotebooksCommandServiceImpl implements NotebooksCommandService {
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<NotebookDTO> create(
            final ProcessRequestDTO<CreateNotebookDTO> request) {
        return processStarter.startProcess(CreateNotebookProcess.class, request);
    }

    @Override
    public ProcessResponseDTO<NotebookDTO> update(final UUID id,
            final ProcessRequestDTO<UpdateNotebookDTO> request) {
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProcessConstants.ENTITY_ID, id)
        );
        return processStarter.startProcess(UpdateNotebookProcess.class, request, variables);
    }

    @Override
    public ProcessResponseDTO<Void> delete(final UUID id) {
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProcessConstants.ENTITY_ID, id)
        );
        return processStarter.startProcess(DeleteNotebookProcess.class, variables);
    }
}
