package com.cycrilabs.vuestra.accounting.api.rules.entity;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * Rule that enriches transactions automatically. A transaction matches if all top-level
 * conditions match; then all actions are applied.
 */
@Getter
@Setter
@NoArgsConstructor
public class RuleDTO extends BaseDTO {
    private UUID id;
    private String name;
    private RuleResourceType resourceType;
    /**
     * Only transactions on or after this date are changed; all if empty.
     */
    private LocalDate effectiveDate;
    private boolean active;
    private List<RuleConditionDTO> conditions;
    private List<RuleActionDTO> actions;
}
