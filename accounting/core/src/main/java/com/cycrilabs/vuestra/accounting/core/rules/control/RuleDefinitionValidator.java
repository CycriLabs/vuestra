package com.cycrilabs.vuestra.accounting.core.rules.control;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.rules.entity.InvalidRuleException;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleConditionType;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleOperator;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionKind;
import com.cycrilabs.vuestra.accounting.core.rules.control.RuleEvaluator.Action;
import com.cycrilabs.vuestra.accounting.core.rules.control.RuleEvaluator.Condition;

/**
 * Validates the structure of rule definitions: operators fit the condition type, values can be
 * parsed and compound conditions have nested conditions.
 */
public final class RuleDefinitionValidator {
    /**
     * Kinds rules can set; the kinds of transfers are only set by transfers.
     */
    private static final List<String> RULE_KINDS = List.of(TransactionKind.STANDARD.name(),
            TransactionKind.ONE_TIME.name(), TransactionKind.FEE.name(),
            TransactionKind.INTEREST.name());
    private static final Map<RuleConditionType, Set<RuleOperator>> OPERATORS = Map.of(
            RuleConditionType.NAME, Set.of(RuleOperator.CONTAINS, RuleOperator.EQUALS),
            RuleConditionType.MERCHANT, Set.of(RuleOperator.EQUALS, RuleOperator.IS_EMPTY),
            RuleConditionType.ACCOUNT, Set.of(RuleOperator.EQUALS),
            RuleConditionType.CATEGORY, Set.of(RuleOperator.EQUALS, RuleOperator.IS_EMPTY),
            RuleConditionType.AMOUNT, Set.of(RuleOperator.EQUALS, RuleOperator.GREATER_THAN,
                    RuleOperator.LESS_THAN),
            RuleConditionType.COMPOUND, Set.of(RuleOperator.AND, RuleOperator.OR));

    private RuleDefinitionValidator() {
    }

    /**
     * @throws InvalidRuleException if the definition is invalid
     */
    public static void validate(final List<Condition> conditions, final List<Action> actions) {
        if (conditions.isEmpty() || actions.isEmpty()) {
            throw new InvalidRuleException("A rule needs at least one condition and one action");
        }
        conditions.forEach(RuleDefinitionValidator::validate);
        actions.forEach(RuleDefinitionValidator::validate);
    }

    private static void validate(final Condition condition) {
        if (!OPERATORS.get(condition.type()).contains(condition.operator())) {
            throw new InvalidRuleException("Operator " + condition.operator()
                    + " is not supported for conditions of type " + condition.type());
        }
        final boolean hasChildren =
                condition.children() != null && !condition.children().isEmpty();
        if (condition.type() == RuleConditionType.COMPOUND) {
            if (!hasChildren) {
                throw new InvalidRuleException("A compound condition needs nested conditions");
            }
            condition.children().forEach(RuleDefinitionValidator::validate);
            return;
        }
        if (hasChildren) {
            throw new InvalidRuleException("Only compound conditions can have nested conditions");
        }
        if (condition.operator() == RuleOperator.IS_EMPTY) {
            return;
        }
        requireValue(condition.value(), "condition " + condition.type());
        switch (condition.type()) {
            case MERCHANT, ACCOUNT, CATEGORY -> parseId(condition.value());
            case AMOUNT -> parseAmount(condition.value());
            default -> {
                // names are plain text
            }
        }
    }

    private static void validate(final Action action) {
        requireValue(action.value(), "action " + action.type());
        switch (action.type()) {
            case SET_CATEGORY, SET_MERCHANT, ADD_TAG -> parseId(action.value());
            case SET_EXCLUDED -> {
                if (!"true".equals(action.value()) && !"false".equals(action.value())) {
                    throw new InvalidRuleException("Excluded must be true or false");
                }
            }
            case SET_KIND -> {
                if (!RULE_KINDS.contains(action.value())) {
                    throw new InvalidRuleException(
                            "Rules can only set the kinds " + RULE_KINDS);
                }
            }
        }
    }

    private static void requireValue(final String value, final String subject) {
        if (value == null || value.isBlank()) {
            throw new InvalidRuleException("The " + subject + " needs a value");
        }
    }

    private static UUID parseId(final String value) {
        try {
            return UUID.fromString(value);
        } catch (final IllegalArgumentException e) {
            throw new InvalidRuleException("Invalid ID: " + value);
        }
    }

    private static BigDecimal parseAmount(final String value) {
        try {
            return new BigDecimal(value);
        } catch (final NumberFormatException e) {
            throw new InvalidRuleException("Invalid amount: " + value);
        }
    }
}
