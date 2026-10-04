package com.cycrilabs.vuestra.accounting.core.rules.control;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.rules.entity.InvalidRuleException;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleActionType;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleConditionType;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleOperator;
import com.cycrilabs.vuestra.accounting.core.rules.control.RuleEvaluator.Action;
import com.cycrilabs.vuestra.accounting.core.rules.control.RuleEvaluator.Condition;

class RuleDefinitionValidatorTest {
    private static final List<Action> ACTIONS =
            List.of(new Action(RuleActionType.SET_CATEGORY, UUID.randomUUID().toString()));

    private static Condition condition(final RuleConditionType type,
            final RuleOperator operator, final String value) {
        return new Condition(type, operator, value, List.of());
    }

    @Test
    void acceptsValidDefinitions() {
        assertThatCode(() -> RuleDefinitionValidator.validate(List.of(
                condition(RuleConditionType.NAME, RuleOperator.CONTAINS, "rewe"),
                condition(RuleConditionType.MERCHANT, RuleOperator.IS_EMPTY, null),
                new Condition(RuleConditionType.COMPOUND, RuleOperator.OR, null, List.of(
                        condition(RuleConditionType.AMOUNT, RuleOperator.LESS_THAN, "10.5"),
                        condition(RuleConditionType.AMOUNT, RuleOperator.GREATER_THAN, "100")))),
                ACTIONS)).doesNotThrowAnyException();
    }

    @Test
    void acceptsKindsRulesCanSet() {
        for (final String kind : List.of("STANDARD", "ONE_TIME", "FEE", "INTEREST")) {
            assertThatCode(() -> RuleDefinitionValidator.validate(
                    List.of(condition(RuleConditionType.NAME, RuleOperator.CONTAINS, "fee")),
                    List.of(new Action(RuleActionType.SET_KIND, kind))))
                    .doesNotThrowAnyException();
        }
    }

    @Test
    void rejectsInvalidDefinitions() {
        assertInvalid(List.of(), ACTIONS);
        assertInvalid(List.of(condition(RuleConditionType.NAME, RuleOperator.CONTAINS, "x")),
                List.of());
        assertInvalid(List.of(condition(RuleConditionType.NAME, RuleOperator.GREATER_THAN, "x")),
                ACTIONS);
        assertInvalid(List.of(condition(RuleConditionType.AMOUNT, RuleOperator.EQUALS, "ten")),
                ACTIONS);
        assertInvalid(List.of(condition(RuleConditionType.CATEGORY, RuleOperator.EQUALS, "x")),
                ACTIONS);
        assertInvalid(List.of(new Condition(RuleConditionType.COMPOUND, RuleOperator.AND, null,
                List.of())), ACTIONS);
        assertInvalid(List.of(condition(RuleConditionType.NAME, RuleOperator.CONTAINS, "x")),
                List.of(new Action(RuleActionType.SET_KIND, "FUNDS_MOVEMENT")));
        assertInvalid(List.of(condition(RuleConditionType.NAME, RuleOperator.CONTAINS, "x")),
                List.of(new Action(RuleActionType.SET_EXCLUDED, "yes")));
    }

    private static void assertInvalid(final List<Condition> conditions,
            final List<Action> actions) {
        assertThatThrownBy(() -> RuleDefinitionValidator.validate(conditions, actions))
                .isInstanceOf(InvalidRuleException.class);
    }
}
