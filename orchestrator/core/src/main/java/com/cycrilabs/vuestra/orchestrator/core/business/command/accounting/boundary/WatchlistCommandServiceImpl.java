package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.watchlist.entity.AddWatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.WatchlistCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.AddWatchlistEntryProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.RemoveWatchlistEntryProcess;

@RequiredArgsConstructor
@RequestScoped
public class WatchlistCommandServiceImpl implements WatchlistCommandService {
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<WatchlistEntryDTO> add(
            final ProcessRequestDTO<AddWatchlistEntryDTO> request) {
        return processStarter.startProcess(AddWatchlistEntryProcess.class, request);
    }

    @Override
    public ProcessResponseDTO<Void> remove(final UUID securityId) {
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProcessConstants.ENTITY_ID, securityId)
        );
        return processStarter.startProcess(RemoveWatchlistEntryProcess.class, variables);
    }
}
