package com.cycrilabs.vuestra.accounting.core.accounts.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.LoanRateType;

@Getter
@Setter
@Entity
@Table(name = "loan_details")
public class LoanDetails extends AccountDetails {
    @Enumerated(EnumType.STRING)
    private LoanRateType rateType;
    @Column(precision = 10, scale = 4)
    private BigDecimal interestRate;
    private Integer termMonths;
    @Column(precision = 19, scale = 4)
    private BigDecimal initialBalance;
}
