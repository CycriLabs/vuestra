package com.cycrilabs.vuestra.accounting.api.rules.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RuleActionDTO {
    @NotNull
    private RuleActionType type;
    @NotBlank
    private String value;
}
