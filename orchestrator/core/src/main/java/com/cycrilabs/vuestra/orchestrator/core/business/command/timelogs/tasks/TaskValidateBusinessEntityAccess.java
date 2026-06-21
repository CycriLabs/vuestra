package com.cycrilabs.vuestra.orchestrator.core.business.command.timelogs.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;

@Named
@Dependent
public class TaskValidateBusinessEntityAccess extends ServiceTask {
    @Override
    protected void execute() {
        // TODO: Implement business entity access validation logic here
    }
}
