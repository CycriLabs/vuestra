package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.AddTagDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.EntryTagsCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.AddEntryTagProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.RemoveEntryTagProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.entity.AccountingProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountAccess;

@RequiredArgsConstructor
@RequestScoped
public class EntryTagsCommandServiceImpl implements EntryTagsCommandService {
    private final AccountAccess accountAccess;
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<Void> add(final UUID entryId,
            final ProcessRequestDTO<AddTagDTO> request) {
        accountAccess.requireEntry(entryId, Permission.WRITE);
        return processStarter.startProcess(AddEntryTagProcess.class, request,
                Map.of(ProcessConstants.ENTITY_ID, entryId));
    }

    @Override
    public ProcessResponseDTO<Void> remove(final UUID entryId, final UUID tagId,
            final ProcessRequestDTO<EmptyDataDTO> request) {
        accountAccess.requireEntry(entryId, Permission.WRITE);
        return processStarter.startProcess(RemoveEntryTagProcess.class, request,
                Map.of(ProcessConstants.ENTITY_ID, entryId,
                        AccountingProcessConstants.TAG_ID, tagId));
    }
}
