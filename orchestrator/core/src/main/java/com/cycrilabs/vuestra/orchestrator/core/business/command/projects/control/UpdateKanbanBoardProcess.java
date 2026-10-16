package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;
import com.cycrilabs.vuestra.projects.api.kanban.entity.UpdateKanbanBoardDTO;

@RequestScoped
public class UpdateKanbanBoardProcess extends BpmnProcess<UpdateKanbanBoardDTO, Void> {
    public static final String BPMN_PROCESS_ID = "update-project-kanban-board";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public Void createResponseData(final ProcessInstanceResult processResult) {
        // No response data is expected
        return null;
    }
}
