package com.cycrilabs.vuestra.orchestrator.web.business.command.accounting.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.watchlist.entity.AddWatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.CreateWatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.ReorderWatchlistGroupsDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistEntryGroupsDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistEntryNotesDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistGroupDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.WatchlistCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.WatchlistCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class WatchlistCommandResourceImpl implements WatchlistCommandResource {
    private final WatchlistCommandService service;

    @Override
    public ProcessResponseDTO<WatchlistEntryDTO> add(
            final ProcessRequestDTO<AddWatchlistEntryDTO> request) {
        return service.add(request);
    }

    @Override
    public ProcessResponseDTO<Void> remove(final UUID securityId) {
        return service.remove(securityId);
    }

    @Override
    public ProcessResponseDTO<WatchlistEntryDTO> updateEntryGroups(final UUID securityId,
            final ProcessRequestDTO<UpdateWatchlistEntryGroupsDTO> request) {
        return WatchlistErrors.answer(() -> service.updateEntryGroups(securityId, request));
    }

    @Override
    public ProcessResponseDTO<WatchlistEntryDTO> updateEntryNotes(final UUID securityId,
            final ProcessRequestDTO<UpdateWatchlistEntryNotesDTO> request) {
        return WatchlistErrors.answer(() -> service.updateEntryNotes(securityId, request));
    }

    @Override
    public ProcessResponseDTO<WatchlistGroupDTO> createGroup(
            final ProcessRequestDTO<CreateWatchlistGroupDTO> request) {
        return WatchlistErrors.answer(() -> service.createGroup(request));
    }

    @Override
    public ProcessResponseDTO<WatchlistGroupDTO> updateGroup(final UUID groupId,
            final ProcessRequestDTO<UpdateWatchlistGroupDTO> request) {
        return WatchlistErrors.answer(() -> service.updateGroup(groupId, request));
    }

    @Override
    public ProcessResponseDTO<Void> deleteGroup(final UUID groupId) {
        return WatchlistErrors.answer(() -> service.deleteGroup(groupId));
    }

    @Override
    public ProcessResponseDTO<List<WatchlistGroupDTO>> reorderGroups(
            final ProcessRequestDTO<ReorderWatchlistGroupsDTO> request) {
        return WatchlistErrors.answer(() -> service.reorderGroups(request));
    }
}
