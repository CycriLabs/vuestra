package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.tasks;

import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.shared.entity.SharedProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.projects.api.milestones.boundary.MilestonesService;
import com.cycrilabs.vuestra.projects.api.milestones.entity.UpdateMilestoneDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateMilestone extends ServiceTask {
    private final MilestonesService milestonesService;

    @Override
    protected void execute() throws Exception {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID milestoneId =
                getVariable(SharedProcessConstants.BUSINESS_IDENTIFIER, UUID.class);
        final UpdateMilestoneDTO payload =
                generalVariableAccessor.getPayload(UpdateMilestoneDTO.class);

        // TODO ExecutionParamDTO.builder()
        //                        .validateOnly(validateOnly)
        //                        .build()
        try {
            milestonesService.update(milestoneId, payload);
            // TODO adapt results
            if (!validateOnly) {
                setVariable(ProcessConstants.PROCESS_RESULT, Integer.valueOf(200));
            }
        } catch (final Exception e) {
            setVariable(ProcessConstants.PROCESS_RESULT,
                    Integer.valueOf(Response.Status.BAD_REQUEST.getStatusCode()));
        }
    }
}
