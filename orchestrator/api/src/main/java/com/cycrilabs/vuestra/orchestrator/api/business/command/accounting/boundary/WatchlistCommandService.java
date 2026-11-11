package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.accounting.api.watchlist.entity.AddWatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.CreateWatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.DuplicateWatchlistGroupException;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.InvalidWatchlistGroupException;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.ReorderWatchlistGroupsDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistEntryGroupsDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistEntryNotesDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistGroupDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface WatchlistCommandService {
    ProcessResponseDTO<WatchlistEntryDTO> add(
            @NotNull @Valid final ProcessRequestDTO<AddWatchlistEntryDTO> payload);

    ProcessResponseDTO<Void> remove(final UUID securityId);

    /**
     * Replaces the groups of the watched security; an unwatched security raises a
     * {@link DataNotFoundException}.
     */
    ProcessResponseDTO<WatchlistEntryDTO> updateEntryGroups(final UUID securityId,
            @NotNull @Valid final ProcessRequestDTO<UpdateWatchlistEntryGroupsDTO> payload)
            throws DataNotFoundException;

    /**
     * Replaces the note of the watched security; {@code null} or a blank note clears it. An
     * unwatched security raises a {@link DataNotFoundException}.
     */
    ProcessResponseDTO<WatchlistEntryDTO> updateEntryNotes(final UUID securityId,
            @NotNull @Valid final ProcessRequestDTO<UpdateWatchlistEntryNotesDTO> payload)
            throws DataNotFoundException;

    /**
     * Creates the group after all existing groups; a duplicate name raises a
     * {@link DuplicateWatchlistGroupException}.
     */
    ProcessResponseDTO<WatchlistGroupDTO> createGroup(
            @NotNull @Valid final ProcessRequestDTO<CreateWatchlistGroupDTO> payload);

    /**
     * Renames the group; an unknown group raises a {@link DataNotFoundException} and a duplicate
     * name a {@link DuplicateWatchlistGroupException}.
     */
    ProcessResponseDTO<WatchlistGroupDTO> updateGroup(final UUID groupId,
            @NotNull @Valid final ProcessRequestDTO<UpdateWatchlistGroupDTO> payload)
            throws DataNotFoundException;

    /**
     * Deletes the group; its securities stay on the watchlist. An unknown group raises a
     * {@link DataNotFoundException}.
     */
    ProcessResponseDTO<Void> deleteGroup(final UUID groupId) throws DataNotFoundException;

    /**
     * Orders the groups as given; an order that does not contain each group exactly once raises
     * an {@link InvalidWatchlistGroupException}.
     */
    ProcessResponseDTO<List<WatchlistGroupDTO>> reorderGroups(
            @NotNull @Valid final ProcessRequestDTO<ReorderWatchlistGroupsDTO> payload);
}
