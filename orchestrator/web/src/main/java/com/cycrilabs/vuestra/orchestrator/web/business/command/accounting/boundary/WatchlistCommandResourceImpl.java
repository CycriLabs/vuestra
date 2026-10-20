package com.cycrilabs.vuestra.orchestrator.web.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.watchlist.entity.AddWatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;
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
}
