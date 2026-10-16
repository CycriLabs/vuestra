package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;

@RequestScoped
public class DeleteKanbanBoardProcess extends BpmnProcess<Void, Void> {
    public static final String BPMN_PROCESS_ID = "delete-project-kanban-board";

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
