package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.tags.boundary.EntryTagsService;
import com.cycrilabs.vuestra.accounting.api.tags.boundary.TagsService;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.AddTagDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskAddEntryTag extends ServiceTask {
    private final EntryTagsService entryTagsService;
    private final TagsService tagsService;

    @Override
    protected void execute() {
        final UUID entryId = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        final AddTagDTO payload = generalVariableAccessor.getPayload(AddTagDTO.class);

        try {
            if (generalVariableAccessor.isValidateOnly()) {
                entryTagsService.read(entryId);
                tagsService.read(payload.getTagId());
            } else {
                entryTagsService.add(entryId, payload);
            }
        } catch (final DataNotFoundException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
