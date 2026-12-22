package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.CreateAccountDTO;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.context.OrganizationMembership;
import com.cycrilabs.vuestra.acl.ext.dto.GrantDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.acl.ext.entity.PrincipalType;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;
import com.cycrilabs.vuestra.service.api.exception.NoSuchEntityException;

class AccountAccessDefaultsTest {
    private static final UUID PERSON = UUID.randomUUID();
    private static final UUID ORGANIZATION = UUID.randomUUID();
    private static final AccessContext CONTEXT = AccessContext.of(PERSON,
            List.of(new OrganizationMembership(ORGANIZATION, false, true)));

    @Test
    void theCurrentPersonOwnsAPrivateAccountByDefault() {
        final CreateAccountDTO account = new CreateAccountDTO();
        // values sent by clients are replaced
        account.setOwnerType(PrincipalType.ORGANIZATION);
        account.setOwnerId(UUID.randomUUID());
        account.setEntries(
                List.of(new GrantDTO(PrincipalType.PERSON, UUID.randomUUID(), Permission.MANAGE)));

        AccountAccessDefaults.apply(account, CONTEXT);

        assertThat(account.getOwnerType()).isEqualTo(PrincipalType.PERSON);
        assertThat(account.getOwnerId()).isEqualTo(PERSON);
        assertThat(account.getVisibility()).isEqualTo(Visibility.PRIVATE);
        assertThat(account.getEntries()).isEmpty();
    }

    @Test
    void organizationsGetReadAndTheCreatorManage() {
        final CreateAccountDTO account = new CreateAccountDTO();
        account.setOrganizationId(ORGANIZATION);
        account.setVisibility(Visibility.AUTHENTICATED);

        AccountAccessDefaults.apply(account, CONTEXT);

        assertThat(account.getOwnerType()).isEqualTo(PrincipalType.ORGANIZATION);
        assertThat(account.getOwnerId()).isEqualTo(ORGANIZATION);
        assertThat(account.getVisibility()).isEqualTo(Visibility.AUTHENTICATED);
        assertThat(account.getEntries()).extracting(GrantDTO::toGrant).containsExactly(
                new Grant(Principal.organization(ORGANIZATION), Permission.READ),
                new Grant(Principal.person(PERSON), Permission.MANAGE));
    }

    @Test
    void foreignOrganizationsAreNotFound() {
        final CreateAccountDTO account = new CreateAccountDTO();
        account.setOrganizationId(UUID.randomUUID());

        assertThatThrownBy(() -> AccountAccessDefaults.apply(account, CONTEXT))
                .isInstanceOf(NoSuchEntityException.class);
    }
}
