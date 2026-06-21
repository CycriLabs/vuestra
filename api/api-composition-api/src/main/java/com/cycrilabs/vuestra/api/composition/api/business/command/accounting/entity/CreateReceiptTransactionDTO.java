package com.cycrilabs.vuestra.api.composition.api.business.command.accounting.entity;

import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateReceiptTransactionDTO {
    @NotBlank
    private String mimeType;
    @NotBlank
    private String name;
}
