package com.cycrilabs.vuestra.accounting.api.watchlist.entity;

import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Note of a watched security; it is trimmed, and {@code null} or a blank note clears it.
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdateWatchlistEntryNotesDTO {
    @Size(max = WatchlistEntryDTO.NOTES_MAX_LENGTH)
    private String notes;
}
