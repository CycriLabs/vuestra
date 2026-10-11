package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

/**
 * Attributes of a transaction that can be changed without affecting balances. Amount, date and
 * status are corrected with counter bookings instead.
 */
@Getter
@Setter
public class UpdateTransactionAttributesDTO {
    private UUID categoryId;
    private UUID merchantId;
    /**
     * Removes the category; a {@code null} category ID leaves it unchanged.
     */
    private boolean clearCategory;
    /**
     * Removes the merchant; a {@code null} merchant ID leaves it unchanged.
     */
    private boolean clearMerchant;
}
