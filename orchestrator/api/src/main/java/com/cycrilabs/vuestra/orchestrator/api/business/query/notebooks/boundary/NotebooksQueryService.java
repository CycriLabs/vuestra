package com.cycrilabs.vuestra.orchestrator.api.business.query.notebooks.boundary;

import com.cycrilabs.vuestra.notes.api.notebooks.entity.NotebookDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

public interface NotebooksQueryService {
    ListDTO<NotebookDTO> readAll();
}
