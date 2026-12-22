package com.cycrilabs.vuestra.accounting.core.accounts.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.CreateAccountDTO;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.acl.ext.dto.GrantDTO;
import com.cycrilabs.vuestra.acl.ext.entity.AclEntryBase;
import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.acl.ext.entity.PrincipalType;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;

class AccountsServiceImplTest {
    @Test
    void newAccountsGetOwnerVisibilityAndEntries() {
        final UUID organization = UUID.randomUUID();
        final CreateAccountDTO payload = new CreateAccountDTO();
        payload.setOwnerType(PrincipalType.ORGANIZATION);
        payload.setOwnerId(organization);
        payload.setVisibility(Visibility.AUTHENTICATED);
        payload.setEntries(List.of(
                new GrantDTO(PrincipalType.ORGANIZATION, organization, Permission.READ)));
        final Account account = new Account();

        AccountsServiceImpl.applyAccess(account, payload);

        assertThat(account.getOwnership().owner())
                .isEqualTo(Principal.organization(organization));
        assertThat(account.getVisibility()).isEqualTo(Visibility.AUTHENTICATED);
        assertThat(account.getAclEntries()).extracting(AclEntryBase::grant).containsExactly(
                new Grant(Principal.organization(organization), Permission.READ));
    }

    @Test
    void newAccountsArePrivateByDefault() {
        final Account account = new Account();

        AccountsServiceImpl.applyAccess(account, new CreateAccountDTO());

        assertThat(account.getOwnership()).isNull();
        assertThat(account.getVisibility()).isEqualTo(Visibility.PRIVATE);
        assertThat(account.getAclEntries()).isEmpty();
    }
}
