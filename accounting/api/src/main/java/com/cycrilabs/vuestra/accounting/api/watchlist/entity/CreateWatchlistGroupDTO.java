package com.cycrilabs.vuestra.accounting.api.watchlist.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Name of the group; it is trimmed and must be unique regardless of case.
 */
@Getter
@Setter
@NoArgsConstructor
public class CreateWatchlistGroupDTO {
    @NotBlank
    @Size(max = 100)
    private String name;
}
