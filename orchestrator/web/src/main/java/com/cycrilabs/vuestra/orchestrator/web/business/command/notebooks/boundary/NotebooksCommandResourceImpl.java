package com.cycrilabs.vuestra.orchestrator.web.business.command.notebooks.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.notes.api.notebooks.entity.CreateNotebookDTO;
import com.cycrilabs.vuestra.notes.api.notebooks.entity.NotebookDTO;
import com.cycrilabs.vuestra.notes.api.notebooks.entity.UpdateNotebookDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.notebooks.boundary.NotebooksCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.notebooks.boundary.NotebooksCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class NotebooksCommandResourceImpl implements NotebooksCommandResource {
    private final NotebooksCommandService service;

    @Override
    public ProcessResponseDTO<NotebookDTO> create(
            final ProcessRequestDTO<CreateNotebookDTO> request) {
        return service.create(request);
    }

    @Override
    public ProcessResponseDTO<NotebookDTO> update(final UUID id,
            final ProcessRequestDTO<UpdateNotebookDTO> request) {
        return service.update(id, request);
    }

    @Override
    public ProcessResponseDTO<Void> delete(final UUID id) {
        return service.delete(id);
    }
}
