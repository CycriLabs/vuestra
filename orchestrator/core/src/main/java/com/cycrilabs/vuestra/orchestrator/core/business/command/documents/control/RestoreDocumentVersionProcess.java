package com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;

@RequestScoped
public class RestoreDocumentVersionProcess extends BpmnProcess<Void, AttachmentDTO> {
    public static final String BPMN_PROCESS_ID = "restore-document-version";
    /**
     * Process variable holding the number of the version to restore.
     */
    public static final String VERSION = "version";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public AttachmentDTO createResponseData(final ProcessInstanceResult processResult) {
        final Map<String, Object> variables = processResult.getVariablesAsMap();
        return processVariableConverter.deserialize(variables.get(ProcessConstants.PROCESS_RESULT),
                AttachmentDTO.class);
    }
}
