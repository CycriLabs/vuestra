package com.cycrilabs.vuestra.accounting.core.rules.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleActionType;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleConditionType;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleOperator;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionKind;
import com.cycrilabs.vuestra.accounting.core.rules.control.RuleEvaluator.Action;
import com.cycrilabs.vuestra.accounting.core.rules.control.RuleEvaluator.Change;
import com.cycrilabs.vuestra.accounting.core.rules.control.RuleEvaluator.Condition;
import com.cycrilabs.vuestra.accounting.core.rules.control.RuleEvaluator.Facts;

class RuleEvaluatorTest {
    private static final UUID CHECKING = UUID.randomUUID();
    private static final UUID GROCERIES = UUID.randomUUID();
    private static final UUID REWE = UUID.randomUUID();
    private static final UUID VACATION = UUID.randomUUID();

    private static Facts facts(final String name, final String amount, final UUID categoryId,
            final TransactionKind kind, final Set<String> locked) {
        return new Facts(name, new BigDecimal(amount), CHECKING, null, categoryId, false, kind,
                Set.of(), locked);
    }

    private static Condition condition(final RuleConditionType type,
            final RuleOperator operator, final String value) {
        return new Condition(type, operator, value, List.of());
    }

    @Test
    void matchesAllTopLevelConditions() {
        final List<Condition> conditions = List.of(
                condition(RuleConditionType.NAME, RuleOperator.CONTAINS, "rewe"),
                condition(RuleConditionType.AMOUNT, RuleOperator.GREATER_THAN, "20"),
                condition(RuleConditionType.ACCOUNT, RuleOperator.EQUALS, CHECKING.toString()),
                condition(RuleConditionType.CATEGORY, RuleOperator.IS_EMPTY, null));

        assertThat(RuleEvaluator.matches(conditions, facts("REWE Markt 123", "-45.10", null,
                TransactionKind.STANDARD, Set.of()))).isTrue();
        assertThat(RuleEvaluator.matches(conditions, facts("REWE Markt 123", "-15", null,
                TransactionKind.STANDARD, Set.of()))).isFalse();
        assertThat(RuleEvaluator.matches(conditions, facts("REWE Markt 123", "-45", GROCERIES,
                TransactionKind.STANDARD, Set.of()))).isFalse();
        assertThat(RuleEvaluator.matches(List.of(), facts("REWE", "-45", null,
                TransactionKind.STANDARD, Set.of()))).isFalse();
    }

    @Test
    void evaluatesCompoundConditions() {
        final List<Condition> conditions = List.of(new Condition(RuleConditionType.COMPOUND,
                RuleOperator.OR, null, List.of(
                condition(RuleConditionType.NAME, RuleOperator.CONTAINS, "rewe"),
                condition(RuleConditionType.NAME, RuleOperator.CONTAINS, "edeka"))));

        assertThat(RuleEvaluator.matches(conditions, facts("EDEKA", "-5", null,
                TransactionKind.STANDARD, Set.of()))).isTrue();
        assertThat(RuleEvaluator.matches(conditions, facts("Aldi", "-5", null,
                TransactionKind.STANDARD, Set.of()))).isFalse();
    }

    @Test
    void plansChangesButKeepsLockedAttributesAndTransferKinds() {
        final List<Action> actions = List.of(
                new Action(RuleActionType.SET_CATEGORY, GROCERIES.toString()),
                new Action(RuleActionType.SET_MERCHANT, REWE.toString()),
                new Action(RuleActionType.ADD_TAG, VACATION.toString()),
                new Action(RuleActionType.SET_KIND, TransactionKind.ONE_TIME.name()));

        assertThat(RuleEvaluator.plan(actions, facts("REWE", "-5", null,
                TransactionKind.STANDARD, Set.of())))
                .extracting(Change::attribute)
                .containsExactly("category", "merchant", "tags", "kind");

        assertThat(RuleEvaluator.plan(actions, facts("REWE", "-5", null,
                TransactionKind.FUNDS_MOVEMENT, Set.of("category", "merchant"))))
                .extracting(Change::attribute)
                .containsExactly("tags");
    }

    @Test
    void skipsValuesThatAreAlreadySet() {
        assertThat(RuleEvaluator.plan(
                List.of(new Action(RuleActionType.SET_CATEGORY, GROCERIES.toString()),
                        new Action(RuleActionType.SET_EXCLUDED, "false")),
                facts("REWE", "-5", GROCERIES, TransactionKind.STANDARD, Set.of()))).isEmpty();
    }
}
