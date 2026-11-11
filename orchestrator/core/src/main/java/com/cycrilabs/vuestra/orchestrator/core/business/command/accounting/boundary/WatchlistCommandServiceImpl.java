package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.boundary;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.watchlist.boundary.WatchlistGroupsService;
import com.cycrilabs.vuestra.accounting.api.watchlist.boundary.WatchlistService;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.AddWatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.CreateWatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.ReorderWatchlistGroupsDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistEntryGroupsDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistEntryNotesDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistGroupDTO;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.WatchlistCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.AddWatchlistEntryProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.CreateWatchlistGroupProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.DeleteWatchlistGroupProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.RemoveWatchlistEntryProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.ReorderWatchlistGroupsProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.UpdateWatchlistEntryGroupsProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.UpdateWatchlistEntryNotesProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.UpdateWatchlistGroupProcess;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class WatchlistCommandServiceImpl implements WatchlistCommandService {
    private final ProcessStarter processStarter;
    private final WatchlistService watchlistService;
    private final WatchlistGroupsService watchlistGroupsService;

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

    @Override
    public ProcessResponseDTO<WatchlistEntryDTO> updateEntryGroups(final UUID securityId,
            final ProcessRequestDTO<UpdateWatchlistEntryGroupsDTO> request)
            throws DataNotFoundException {
        watchlistService.readEntry(securityId);
        return processStarter.startProcess(UpdateWatchlistEntryGroupsProcess.class, request,
                Map.of(ProcessConstants.ENTITY_ID, securityId));
    }

    @Override
    public ProcessResponseDTO<WatchlistEntryDTO> updateEntryNotes(final UUID securityId,
            final ProcessRequestDTO<UpdateWatchlistEntryNotesDTO> request)
            throws DataNotFoundException {
        watchlistService.readEntry(securityId);
        return processStarter.startProcess(UpdateWatchlistEntryNotesProcess.class, request,
                Map.of(ProcessConstants.ENTITY_ID, securityId));
    }

    @Override
    public ProcessResponseDTO<WatchlistGroupDTO> createGroup(
            final ProcessRequestDTO<CreateWatchlistGroupDTO> request) {
        return processStarter.startProcess(CreateWatchlistGroupProcess.class, request);
    }

    @Override
    public ProcessResponseDTO<WatchlistGroupDTO> updateGroup(final UUID groupId,
            final ProcessRequestDTO<UpdateWatchlistGroupDTO> request)
            throws DataNotFoundException {
        watchlistGroupsService.read(groupId);
        return processStarter.startProcess(UpdateWatchlistGroupProcess.class, request,
                Map.of(ProcessConstants.ENTITY_ID, groupId));
    }

    @Override
    public ProcessResponseDTO<Void> deleteGroup(final UUID groupId) throws DataNotFoundException {
        watchlistGroupsService.read(groupId);
        return processStarter.startProcess(DeleteWatchlistGroupProcess.class,
                Map.of(ProcessConstants.ENTITY_ID, groupId));
    }

    @Override
    public ProcessResponseDTO<List<WatchlistGroupDTO>> reorderGroups(
            final ProcessRequestDTO<ReorderWatchlistGroupsDTO> request) {
        return processStarter.startProcess(ReorderWatchlistGroupsProcess.class, request);
    }
}
