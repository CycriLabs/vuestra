package com.cycrilabs.vuestra.api.composition.api.business.command.accounting.entity;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AttachReceiptDTO {
    private UUID transactionId;
    @NotBlank
    private String mimeType;
    @NotBlank
    private String name;
}
