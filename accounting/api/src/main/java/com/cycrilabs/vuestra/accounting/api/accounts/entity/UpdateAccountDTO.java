package com.cycrilabs.vuestra.accounting.api.accounts.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.validation.constraints.IsoCurrency;

@Getter
@Setter
@NoArgsConstructor
public class UpdateAccountDTO {
    /**
     * Each account can have a name that is freely chosen by the user.
     */
    private String name;
    /**
     * The description of the account can be used to store additional information.
     */
    private String description;
    @IsoCurrency
    private String currency;
    private AccountStatus status;
    /**
     * Institution to which the account belongs.
     */
    private UUID institutionId;
}
