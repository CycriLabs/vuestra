package com.cycrilabs.vuestra.accounting.api.rules.entity;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Creates a rule or replaces an existing rule with all its conditions and actions.
 */
@Getter
@Setter
@NoArgsConstructor
public class SaveRuleDTO {
    @NotBlank
    private String name;
    /**
     * Only transactions on or after this date are changed; all if empty.
     */
    private LocalDate effectiveDate;
    private boolean active = true;
    @NotEmpty
    private List<@Valid RuleConditionDTO> conditions;
    @NotEmpty
    private List<@Valid RuleActionDTO> actions;
}
