package com.cycrilabs.vuestra.accounting.api.rules.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Applies a rule to the existing final transactions.
 */
@Getter
@Setter
@NoArgsConstructor
public class ApplyRuleDTO {
    /**
     * Only counts the matching transactions and the changes without applying them.
     */
    private boolean dryRun;
}
