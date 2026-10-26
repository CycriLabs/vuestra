package com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;

@RequestScoped
public class DeleteDocumentFolderProcess extends BpmnProcess<Void, Void> {
    public static final String BPMN_PROCESS_ID = "delete-document-folder";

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
