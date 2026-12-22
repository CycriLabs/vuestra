package com.cycrilabs.vuestra.nexus.api.receipts.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data transfer object that represents a parsed receipt.
 */
@Getter
@Setter
@NoArgsConstructor
public class ReceiptDTO {
    /**
     * Receipt category. Can be any arbitrary string.
     */
    private String category;
    /**
     * Receipt description. Can be any arbitrary string.
     */
    private String description;
    /**
     * Receipt amount.
     */
    private BigDecimal amount;
    /**
     * Day the receipt was issued.
     */
    private LocalDate date;
    /**
     * Local time printed on the receipt; empty if there is none.
     */
    private LocalTime time;
    /**
     * Receipt items. Each item represents a part of the transaction amount. The sum of the
     * amounts of the items must match the transaction amount. If not transaction item is provided,
     * one transaction item is derived base on the whole transaction.
     */
    private List<ReceiptItemDTO> items;
}
