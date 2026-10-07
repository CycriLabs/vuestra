package com.cycrilabs.vuestra.orchestrator.core.business.command.notes.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;
import com.cycrilabs.vuestra.notes.api.notes.entity.CreateNoteVersionDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteVersionSummaryDTO;

@RequestScoped
public class CreateNoteVersionProcess
        extends BpmnProcess<CreateNoteVersionDTO, NoteVersionSummaryDTO> {
    public static final String BPMN_PROCESS_ID = "create-note-version";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public NoteVersionSummaryDTO createResponseData(final ProcessInstanceResult processResult) {
        final Map<String, Object> variables = processResult.getVariablesAsMap();
        return processVariableConverter.deserialize(variables.get(ProcessConstants.PROCESS_RESULT),
                NoteVersionSummaryDTO.class);
    }
}
