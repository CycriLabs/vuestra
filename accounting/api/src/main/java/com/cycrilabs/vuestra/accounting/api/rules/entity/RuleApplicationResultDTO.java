package com.cycrilabs.vuestra.accounting.api.rules.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RuleApplicationResultDTO {
    private boolean dryRun;
    /**
     * Number of transactions matching the conditions.
     */
    private int matched;
    /**
     * Number of transactions that were (or would be) changed.
     */
    private int changed;
}
