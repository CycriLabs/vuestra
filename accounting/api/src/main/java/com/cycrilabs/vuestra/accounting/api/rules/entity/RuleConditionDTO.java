package com.cycrilabs.vuestra.accounting.api.rules.entity;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RuleConditionDTO {
    @NotNull
    private RuleConditionType type;
    @NotNull
    private RuleOperator operator;
    /**
     * Value to compare with; empty for {@code IS_EMPTY} and compound conditions.
     */
    private String value;
    /**
     * Nested conditions of a {@link RuleConditionType#COMPOUND compound} condition.
     */
    private List<@Valid RuleConditionDTO> conditions;
}
