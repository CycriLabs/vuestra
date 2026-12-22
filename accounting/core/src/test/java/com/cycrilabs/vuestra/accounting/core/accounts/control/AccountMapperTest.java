package com.cycrilabs.vuestra.accounting.core.accounts.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountType;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.accounting.core.balances.entity.CurrentBalance;
import com.cycrilabs.vuestra.accounting.core.institutions.control.InstitutionMapperImpl;

class AccountMapperTest {
    private final AccountMapper mapper = new AccountMapperImpl(new InstitutionMapperImpl());

    @Test
    void takesTheBalancesFromTheCurrentBalance() {
        final Account account = new Account();
        account.setName("Checking");
        account.setType(AccountType.DEPOSITORY);

        final AccountDTO dto = mapper.toDTO(account,
                new CurrentBalance(new BigDecimal("970"), new BigDecimal("950")));

        assertThat(dto.getName()).isEqualTo("Checking");
        assertThat(dto.getBalance()).isEqualByComparingTo("970");
        assertThat(dto.getCashBalance()).isEqualByComparingTo("950");
    }
}
