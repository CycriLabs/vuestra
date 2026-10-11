package com.cycrilabs.vuestra.accounting.core.rules.control;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleResourceType;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionKind;
import com.cycrilabs.vuestra.accounting.core.categories.entity.Category;
import com.cycrilabs.vuestra.accounting.core.merchants.entity.Merchant;
import com.cycrilabs.vuestra.accounting.core.rules.boundary.RulesRepository;
import com.cycrilabs.vuestra.accounting.core.rules.control.RuleEvaluator.Action;
import com.cycrilabs.vuestra.accounting.core.rules.control.RuleEvaluator.Change;
import com.cycrilabs.vuestra.accounting.core.rules.control.RuleEvaluator.Condition;
import com.cycrilabs.vuestra.accounting.core.rules.control.RuleEvaluator.Facts;
import com.cycrilabs.vuestra.accounting.core.rules.entity.Rule;
import com.cycrilabs.vuestra.accounting.core.rules.entity.RuleApplication;
import com.cycrilabs.vuestra.accounting.core.rules.entity.RuleCondition;
import com.cycrilabs.vuestra.accounting.core.tags.boundary.TaggablesRepository;
import com.cycrilabs.vuestra.accounting.core.tags.entity.Tag;
import com.cycrilabs.vuestra.accounting.core.tags.entity.TaggableType;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;

/**
 * Applies rules to transactions. Every rule evaluates the transaction as it was before any rule
 * was applied, so rules never trigger each other. Changes are logged per rule.
 */
@RequiredArgsConstructor
@RequestScoped
public class RuleEngine {
    private final RulesRepository repository;
    private final TaggablesRepository taggablesRepository;

    private List<Rule> activeRules;

    /**
     * Changes a rule made to a transaction.
     */
    public record Applied(Rule rule, List<Change> changes) {
    }

    /**
     * Applies the active rules to a new transaction before it is persisted. Tags and logs need
     * the ID of the transaction and are written by {@link #record(Transaction, List)} after
     * persisting.
     *
     * @param accountId the account of the transaction
     */
    public List<Applied> applyActiveRules(final Transaction transaction, final UUID accountId) {
        if (activeRules == null) {
            activeRules = repository.findActive(RuleResourceType.TRANSACTION);
        }
        final Facts facts = facts(transaction, accountId, Set.of());
        final List<Applied> applied = new ArrayList<>();
        for (final Rule rule : activeRules) {
            final List<Change> changes = evaluate(rule, transaction, facts);
            if (!changes.isEmpty()) {
                applied.add(new Applied(rule, changes));
            }
        }
        return applied;
    }

    /**
     * Writes the tags and the log of the applied rules of a persisted transaction.
     */
    public void record(final Transaction transaction, final List<Applied> applied) {
        for (final Applied application : applied) {
            for (final Change change : application.changes()) {
                if (RuleEvaluator.TAGS.equals(change.attribute())) {
                    taggablesRepository.persist(transaction.getId(),
                            repository.getReference(Tag.class, UUID.fromString(change.to())),
                            TaggableType.TRANSACTION);
                }
            }
            final RuleApplication log = new RuleApplication();
            log.setRuleId(application.rule().getId());
            log.setRuleName(application.rule().getName());
            log.setEntryId(transaction.getId());
            log.setChanges(toJson(application.changes()));
            repository.persist(log);
        }
    }

    /**
     * Evaluates the rule against the given facts and applies its changes to the transaction
     * (except tags, see {@link #record(Transaction, List)}).
     *
     * @return the changes; empty if the rule does not match
     */
    public List<Change> evaluate(final Rule rule, final Transaction transaction,
            final Facts facts) {
        if (rule.getEffectiveDate() != null
                && transaction.getDate().isBefore(rule.getEffectiveDate())) {
            return List.of();
        }
        if (!RuleEvaluator.matches(conditions(rule), facts)) {
            return List.of();
        }
        final List<Change> changes = RuleEvaluator.plan(actions(rule), facts);
        changes.forEach(change -> apply(transaction, change));
        return changes;
    }

    public static Facts facts(final Transaction transaction, final UUID accountId,
            final Set<UUID> tagIds) {
        return new Facts(transaction.getName(), transaction.getAmount(), accountId,
                transaction.getMerchant() == null ? null : transaction.getMerchant().getId(),
                transaction.getCategory() == null ? null : transaction.getCategory().getId(),
                transaction.isExcluded(), transaction.getKind(), tagIds,
                transaction.getLockedAttributes());
    }

    private void apply(final Transaction transaction, final Change change) {
        switch (change.attribute()) {
            case RuleEvaluator.CATEGORY -> {
                final Category previous = transaction.getCategory();
                transaction.setCategory(
                        repository.getReference(Category.class, UUID.fromString(change.to())));
                transaction.moveItemsFromCategory(previous);
            }
            case RuleEvaluator.MERCHANT -> transaction.setMerchant(
                    repository.getReference(Merchant.class, UUID.fromString(change.to())));
            case RuleEvaluator.EXCLUDED ->
                    transaction.setExcluded(Boolean.parseBoolean(change.to()));
            case RuleEvaluator.KIND -> transaction.setKind(TransactionKind.valueOf(change.to()));
            default -> {
                // tags are added when recording
            }
        }
    }

    /**
     * Builds the condition tree of the rule from its flat list of conditions.
     */
    static List<Condition> conditions(final Rule rule) {
        final Map<RuleCondition, List<RuleCondition>> children = new HashMap<>();
        final List<RuleCondition> roots = new ArrayList<>();
        for (final RuleCondition condition : rule.getConditions()) {
            if (condition.getParent() == null) {
                roots.add(condition);
            } else {
                children.computeIfAbsent(condition.getParent(), p -> new ArrayList<>())
                        .add(condition);
            }
        }
        return roots.stream().map(root -> toCondition(root, children)).toList();
    }

    private static Condition toCondition(final RuleCondition condition,
            final Map<RuleCondition, List<RuleCondition>> children) {
        return new Condition(condition.getConditionType(), condition.getOperator(),
                condition.getValue(), children.getOrDefault(condition, List.of())
                .stream()
                .map(child -> toCondition(child, children))
                .toList());
    }

    static List<Action> actions(final Rule rule) {
        return rule.getActions()
                .stream()
                .map(action -> new Action(action.getActionType(), action.getValue()))
                .toList();
    }

    private static String toJson(final List<Change> changes) {
        return changes.stream()
                .map(change -> "{\"attribute\":" + quote(change.attribute()) + ",\"from\":"
                        + quote(change.from()) + ",\"to\":" + quote(change.to()) + "}")
                .collect(Collectors.joining(",", "[", "]"));
    }

    private static String quote(final String value) {
        return value == null
               ? "null"
               : "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }
}
