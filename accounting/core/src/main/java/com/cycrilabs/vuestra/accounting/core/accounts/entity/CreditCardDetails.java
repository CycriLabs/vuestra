package com.cycrilabs.vuestra.accounting.core.accounts.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "credit_card_details")
public class CreditCardDetails extends AccountDetails {
    @Column(precision = 19, scale = 4)
    private BigDecimal availableCredit;
    @Column(precision = 19, scale = 4)
    private BigDecimal minimumPayment;
    @Column(precision = 10, scale = 4)
    private BigDecimal apr;
    private LocalDate expirationDate;
    @Column(precision = 19, scale = 4)
    private BigDecimal annualFee;
}
