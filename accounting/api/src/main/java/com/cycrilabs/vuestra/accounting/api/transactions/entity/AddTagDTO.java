package com.cycrilabs.vuestra.accounting.api.transactions.entity;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddTagDTO {
    @NotNull
    private UUID tagId;
}
