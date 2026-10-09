package com.cycrilabs.vuestra.orchestrator.web.business.query.notebooks.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.notes.api.notebooks.entity.NotebookDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.notebooks.boundary.NotebooksQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.notebooks.boundary.NotebooksQueryResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@RequiredArgsConstructor
@RequestScoped
public class NotebooksQueryResourceImpl implements NotebooksQueryResource {
    private final NotebooksQueryService service;

    @Override
    public ListDTO<NotebookDTO> readAll() {
        return service.readAll();
    }
}
