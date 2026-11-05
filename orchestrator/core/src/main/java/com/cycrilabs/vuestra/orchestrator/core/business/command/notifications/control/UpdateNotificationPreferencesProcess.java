package com.cycrilabs.vuestra.orchestrator.core.business.command.notifications.control;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;
import com.cycrilabs.vuestra.notifications.api.preferences.entity.UpdateNotificationPreferencesDTO;

@RequestScoped
public class UpdateNotificationPreferencesProcess
        extends BpmnProcess<UpdateNotificationPreferencesDTO, Void> {
    public static final String BPMN_PROCESS_ID = "update-notification-preferences";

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
