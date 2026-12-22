package com.cycrilabs.vuestra.accounting.core.access.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.core.accounts.boundary.AccountsRepository;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.accounting.core.entries.boundary.EntriesRepository;
import com.cycrilabs.vuestra.accounting.core.entries.entity.Entry;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;
import com.cycrilabs.vuestra.accounting.core.transfers.boundary.TransfersRepository;
import com.cycrilabs.vuestra.accounting.core.transfers.entity.Transfer;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Ownership;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

class AccountAccessServiceImplTest {
    private static final UUID ME = UUID.randomUUID();
    private static final AccessContext CONTEXT = AccessContext.of(ME, List.of());

    private final Account own = account(ME);
    private final Account shared = account(UUID.randomUUID());
    private final Account hidden = account(UUID.randomUUID());

    AccountAccessServiceImplTest() {
        shared.addAclEntry(new Grant(Principal.person(ME), Permission.READ));
    }

    @Test
    void accountsRequireThePermission() throws DataNotFoundException {
        assertThat(service(own, null, null).requireAccount(own.getId(), CONTEXT,
                Permission.WRITE)).isEqualTo(Permission.MANAGE);
        assertThat(service(shared, null, null).requireAccount(shared.getId(), CONTEXT,
                Permission.READ)).isEqualTo(Permission.READ);
        assertThatThrownBy(() -> service(shared, null, null).requireAccount(shared.getId(),
                CONTEXT, Permission.WRITE)).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service(hidden, null, null).requireAccount(hidden.getId(),
                CONTEXT, Permission.READ)).isInstanceOf(DataNotFoundException.class);
    }

    @Test
    void entriesFollowTheirAccount() throws DataNotFoundException {
        final Transaction readable = transaction(shared);
        final Transaction unreadable = transaction(hidden);

        assertThat(service(null, readable, null).requireEntry(readable.getId(), CONTEXT,
                Permission.READ)).isEqualTo(Permission.READ);
        assertThatThrownBy(() -> service(null, readable, null).requireEntry(readable.getId(),
                CONTEXT, Permission.WRITE)).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service(null, unreadable, null).requireEntry(
                unreadable.getId(), CONTEXT, Permission.READ))
                .isInstanceOf(DataNotFoundException.class);
    }

    @Test
    void entriesHaveToBelongToTheGivenAccount() throws DataNotFoundException {
        final Transaction entry = transaction(own);

        assertThat(service(null, entry, null).requireEntry(own.getId(), entry.getId(), CONTEXT,
                Permission.WRITE)).isEqualTo(Permission.MANAGE);
        assertThatThrownBy(() -> service(null, entry, null).requireEntry(shared.getId(),
                entry.getId(), CONTEXT, Permission.READ))
                .isInstanceOf(DataNotFoundException.class);
    }

    @Test
    void transfersAreReadableFromEitherAccountButChangingNeedsBoth()
            throws DataNotFoundException {
        final Transfer toHidden = transfer(own, hidden);

        assertThat(service(null, null, toHidden).requireTransfer(toHidden.getId(), CONTEXT,
                Permission.READ)).isEqualTo(Permission.READ);
        assertThatThrownBy(() -> service(null, null, toHidden).requireTransfer(toHidden.getId(),
                CONTEXT, Permission.WRITE)).isInstanceOf(AccessDeniedException.class);

        final Transfer betweenHidden = transfer(hidden, hidden);
        assertThatThrownBy(() -> service(null, null, betweenHidden).requireTransfer(
                betweenHidden.getId(), CONTEXT, Permission.READ))
                .isInstanceOf(DataNotFoundException.class);
    }

    @Test
    void theLowerPermissionCountsForTransfers() {
        assertThat(AccountAccessServiceImpl.ofTransfer(Optional.of(Permission.MANAGE),
                Optional.of(Permission.WRITE))).contains(Permission.WRITE);
        assertThat(AccountAccessServiceImpl.ofTransfer(Optional.of(Permission.READ),
                Optional.of(Permission.MANAGE))).contains(Permission.READ);
        assertThat(AccountAccessServiceImpl.ofTransfer(Optional.empty(),
                Optional.of(Permission.MANAGE))).contains(Permission.READ);
        assertThat(AccountAccessServiceImpl.ofTransfer(Optional.empty(), Optional.empty()))
                .isEmpty();
    }

    private static Account account(final UUID owner) {
        final Account account = new Account();
        account.setId(UUID.randomUUID());
        account.setOwnership(new Ownership(Principal.person(owner)));
        account.setVisibility(Visibility.PRIVATE);
        return account;
    }

    private static Transaction transaction(final Account account) {
        final Transaction transaction = new Transaction();
        transaction.setId(UUID.randomUUID());
        transaction.setAccount(account);
        return transaction;
    }

    private static Transfer transfer(final Account from, final Account to) {
        final Transfer transfer = new Transfer();
        transfer.setId(UUID.randomUUID());
        transfer.setOutflowTransaction(transaction(from));
        transfer.setInflowTransaction(transaction(to));
        return transfer;
    }

    /**
     * The service with repositories that only hold the given entities.
     */
    private static AccountAccessServiceImpl service(final Account account, final Entry entry,
            final Transfer transfer) {
        return new AccountAccessServiceImpl(new AccountsRepository(null) {
            @Override
            public Account findById(final UUID id) {
                return account;
            }
        }, new EntriesRepository() {
            @Override
            public Entry findById(final UUID id) {
                return entry;
            }
        }, new TransfersRepository(null) {
            @Override
            public Transfer findById(final UUID id) {
                return transfer;
            }
        });
    }
}
