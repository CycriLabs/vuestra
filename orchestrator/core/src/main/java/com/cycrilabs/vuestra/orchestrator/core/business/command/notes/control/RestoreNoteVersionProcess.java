package com.cycrilabs.vuestra.orchestrator.core.business.command.notes.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;

@RequestScoped
public class RestoreNoteVersionProcess extends BpmnProcess<Void, NoteDTO> {
    public static final String BPMN_PROCESS_ID = "restore-note-version";
    /**
     * Process variable holding the ID of the version to restore.
     */
    public static final String VERSION_ID = "versionId";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public NoteDTO createResponseData(final ProcessInstanceResult processResult) {
        final Map<String, Object> variables = processResult.getVariablesAsMap();
        return processVariableConverter.deserialize(variables.get(ProcessConstants.PROCESS_RESULT),
                NoteDTO.class);
    }
}
