package com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import java.util.stream.Stream;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import com.cycrilabs.vuestra.accounting.api.categories.entity.InvalidCategoryException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidStatusTransitionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidTransactionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.InvalidTransferException;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.InvalidStatusTransition;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

class ExpectedExceptionsTest {
    private static final UUID ID = UUID.fromString("00000000-0000-4000-8000-000000000001");

    @ParameterizedTest
    @MethodSource("expectedExceptions")
    void keepsMessageAndCauseOfExpectedExceptions(final Exception exception) {
        assertThat(ExpectedExceptions.translate(exception))
                .isInstanceOf(BadRequestException.class)
                .hasMessage(exception.getMessage())
                .hasCause(exception);
    }

    static Stream<Exception> expectedExceptions() {
        return Stream.of(new DataNotFoundException("Issue not found."),
                new DuplicateEntityKeyException("Workflow \"Delivery\" already exists."),
                new InvalidCategoryException("Categories already exist."),
                new InvalidTransactionException("Items do not add up."),
                new InvalidTransferException("Only pending transfers can be rejected"),
                new InvalidStatusTransitionException(ID, TransactionStatus.FINAL,
                        TransactionStatus.DISCARD),
                new InvalidStatusTransition(ID, AttachmentStatus.DELETED,
                        AttachmentStatus.PUBLISHED));
    }

    @ParameterizedTest
    @MethodSource("otherExceptions")
    void returnsOtherExceptionsUnchanged(final Exception exception) {
        assertThat(ExpectedExceptions.translate(exception)).isSameAs(exception);
    }

    static Stream<Exception> otherExceptions() {
        return Stream.of(new NullPointerException("internal"),
                new IllegalStateException("internal"),
                new NotFoundException("answered by its own mapper"),
                new OrganizationAccessDeniedException("answered by the resource"));
    }
}
