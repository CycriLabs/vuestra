package com.cycrilabs.vuestra.nexus.ai.api.receipts.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.json.bind.annotation.JsonbTypeDeserializer;
import jakarta.json.bind.annotation.JsonbTypeSerializer;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.jax.rs.ext.jsonb.deserializers.LocalDateTimeDeserializer;
import com.cycrilabs.vuestra.jax.rs.ext.jsonb.serializers.LocalDateTimeSerializer;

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
     * Receipt issue date.
     */
    @JsonbTypeDeserializer(LocalDateTimeDeserializer.class)
    @JsonbTypeSerializer(LocalDateTimeSerializer.class)
    private LocalDateTime issueDate;
    /**
     * Receipt items. Each item represents a part of the transaction amount. The sum of the
     * amounts of the items must match the transaction amount. If not transaction item is provided,
     * one transaction item is derived base on the whole transaction.
     */
    private List<ReceiptItemDTO> items;
}
