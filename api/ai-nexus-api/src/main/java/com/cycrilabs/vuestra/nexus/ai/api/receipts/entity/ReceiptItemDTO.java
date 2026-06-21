package com.cycrilabs.vuestra.nexus.ai.api.receipts.entity;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ReceiptItemDTO {
    /**
     * Receipt item category. Can be any arbitrary string.
     */
    private String category;
    /**
     * Receipt item description. Can be any arbitrary string.
     */
    private String description;
    /**
     * Receipt item amount.
     */
    private BigDecimal amount;
}
