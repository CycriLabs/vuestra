package com.cycrilabs.vuestra.accounting.core.rules.control;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleActionType;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleConditionType;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleOperator;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionKind;

/**
 * Evaluates rules against transactions without side effects: decides whether a transaction
 * matches the conditions of a rule and which changes the actions of the rule make.
 */
public final class RuleEvaluator {
    /**
     * Attributes a rule can change; also the names used to lock attributes against rules.
     */
    public static final String CATEGORY = "category";
    public static final String MERCHANT = "merchant";
    public static final String TAGS = "tags";
    public static final String EXCLUDED = "excluded";
    public static final String KIND = "kind";

    /**
     * Kinds that are only set by transfers and never changed by rules.
     */
    private static final Set<TransactionKind> TRANSFER_KINDS = Set.of(
            TransactionKind.FUNDS_MOVEMENT, TransactionKind.CC_PAYMENT,
            TransactionKind.LOAN_PAYMENT);

    private RuleEvaluator() {
    }

    public record Condition(RuleConditionType type, RuleOperator operator, String value,
                            List<Condition> children) {
    }

    public record Action(RuleActionType type, String value) {
    }

    /**
     * The attributes of a transaction that conditions check and actions change.
     *
     * @param lockedAttributes attributes changed manually, which rules must not change
     */
    public record Facts(String name, BigDecimal amount, UUID accountId, UUID merchantId,
                        UUID categoryId, boolean excluded, TransactionKind kind,
                        Set<UUID> tagIds, Set<String> lockedAttributes) {
    }

    public record Change(String attribute, String from, String to) {
    }

    /**
     * A transaction matches if all top-level conditions match.
     */
    public static boolean matches(final List<Condition> conditions, final Facts facts) {
        return !conditions.isEmpty()
                && conditions.stream().allMatch(condition -> matches(condition, facts));
    }

    private static boolean matches(final Condition condition, final Facts facts) {
        return switch (condition.type()) {
            case NAME -> {
                final String name =
                        facts.name() == null ? "" : facts.name().toLowerCase(Locale.ROOT);
                final String value = condition.value().toLowerCase(Locale.ROOT);
                yield condition.operator() == RuleOperator.CONTAINS
                      ? name.contains(value)
                      : name.equals(value);
            }
            case MERCHANT -> matchesId(condition, facts.merchantId());
            case ACCOUNT -> matchesId(condition, facts.accountId());
            case CATEGORY -> matchesId(condition, facts.categoryId());
            case AMOUNT -> {
                final int comparison =
                        facts.amount().abs().compareTo(new BigDecimal(condition.value()));
                yield switch (condition.operator()) {
                    case GREATER_THAN -> comparison > 0;
                    case LESS_THAN -> comparison < 0;
                    default -> comparison == 0;
                };
            }
            case COMPOUND -> condition.operator() == RuleOperator.OR
                             ? condition.children().stream().anyMatch(c -> matches(c, facts))
                             : condition.children().stream().allMatch(c -> matches(c, facts));
        };
    }

    private static boolean matchesId(final Condition condition, final UUID id) {
        return condition.operator() == RuleOperator.IS_EMPTY
               ? id == null
               : id != null && id.toString().equals(condition.value());
    }

    /**
     * Returns the changes the actions make to the transaction. Locked attributes, values that
     * are already set and kinds of transfers are left unchanged.
     */
    public static List<Change> plan(final List<Action> actions, final Facts facts) {
        final List<Change> changes = new ArrayList<>();
        for (final Action action : actions) {
            switch (action.type()) {
                case SET_CATEGORY -> change(changes, facts, CATEGORY,
                        Objects.toString(facts.categoryId(), null), action.value());
                case SET_MERCHANT -> change(changes, facts, MERCHANT,
                        Objects.toString(facts.merchantId(), null), action.value());
                case SET_EXCLUDED -> change(changes, facts, EXCLUDED,
                        Boolean.toString(facts.excluded()), action.value());
                case SET_KIND -> {
                    if (!TRANSFER_KINDS.contains(facts.kind())) {
                        change(changes, facts, KIND, facts.kind().name(), action.value());
                    }
                }
                case ADD_TAG -> {
                    if (!facts.tagIds().contains(UUID.fromString(action.value()))) {
                        changes.add(new Change(TAGS, null, action.value()));
                    }
                }
            }
        }
        return changes;
    }

    private static void change(final List<Change> changes, final Facts facts,
            final String attribute, final String from, final String to) {
        if (!facts.lockedAttributes().contains(attribute) && !to.equals(from)) {
            changes.add(new Change(attribute, from, to));
        }
    }
}
