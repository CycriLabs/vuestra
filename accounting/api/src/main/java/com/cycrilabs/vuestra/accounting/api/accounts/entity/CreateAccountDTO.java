package com.cycrilabs.vuestra.accounting.api.accounts.entity;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.validation.constraints.IsoCurrency;

@Getter
@Setter
@NoArgsConstructor
public class CreateAccountDTO {
    /**
     * Each account can have a name that is freely chosen by the user.
     */
    @NotBlank
    private String name;
    /**
     * The description of the account can be used to store additional information.
     */
    private String description;
    @NotNull
    @IsoCurrency
    private String currency;
    @NotNull
    private AccountStatus status;
    /**
     * The initial balance of the account. This is the balance of the account at the time of
     * creation. It can be zero or any other value. If not provided, the initial balance is zero.
     */
    private BigDecimal initialBalance;
    /**
     * Institution to which the account belongs.
     */
    private UUID institutionId;
    /**
     * User who is creating the account.
     */
    @NotNull
    private String creator;
}
