package com.cycrilabs.vuestra.accounting.api.accounts.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.institutions.entity.InstitutionDTO;
import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
@NoArgsConstructor
public class AccountDTO extends BaseDTO {
    /**
     * Internal unique identifier of the account. Can be used to reference the account in the
     * system.
     */
    private UUID id;
    /**
     * Each account can have a name that is freely chosen by the user.
     */
    private String name;
    /**
     * The description of the account can be used to store additional information about the account.
     */
    private String description;
    private String currency;
    private AccountStatus status;
    private InstitutionDTO institution;
}
