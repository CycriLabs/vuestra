package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.tags.boundary.EntryTagsService;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.entity.AccountingProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskRemoveEntryTag extends ServiceTask {
    private final EntryTagsService entryTagsService;

    @Override
    protected void execute() {
        final UUID entryId = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        final UUID tagId = getVariable(AccountingProcessConstants.TAG_ID, UUID.class);

        try {
            if (generalVariableAccessor.isValidateOnly()) {
                entryTagsService.read(entryId);
            } else {
                entryTagsService.remove(entryId, tagId);
            }
        } catch (final DataNotFoundException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
