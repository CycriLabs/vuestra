package com.cycrilabs.vuestra.accounting.api.transfers.entity;

import java.time.LocalDate;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Searches for unlinked transactions that look like the two sides of a transfer and suggests
 * them as pending transfers.
 */
@Getter
@Setter
@NoArgsConstructor
public class MatchTransfersDTO {
    /**
     * Only transactions on or after this date are matched; all transactions if not provided.
     */
    private LocalDate since;
}
