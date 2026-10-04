package com.cycrilabs.vuestra.accounting.core.rules.control;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.rules.boundary.RulesService;
import com.cycrilabs.vuestra.accounting.api.rules.entity.ApplyRuleDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.InvalidRuleException;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleActionDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleApplicationResultDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleConditionDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleOperator;
import com.cycrilabs.vuestra.accounting.api.rules.entity.SaveRuleDTO;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.accounting.core.categories.entity.Category;
import com.cycrilabs.vuestra.accounting.core.merchants.entity.Merchant;
import com.cycrilabs.vuestra.accounting.core.reporting.boundary.ReportsRepository;
import com.cycrilabs.vuestra.accounting.core.rules.boundary.RulesRepository;
import com.cycrilabs.vuestra.accounting.core.rules.control.RuleEngine.Applied;
import com.cycrilabs.vuestra.accounting.core.rules.control.RuleEvaluator.Action;
import com.cycrilabs.vuestra.accounting.core.rules.control.RuleEvaluator.Change;
import com.cycrilabs.vuestra.accounting.core.rules.control.RuleEvaluator.Condition;
import com.cycrilabs.vuestra.accounting.core.rules.entity.Rule;
import com.cycrilabs.vuestra.accounting.core.rules.entity.RuleAction;
import com.cycrilabs.vuestra.accounting.core.rules.entity.RuleCondition;
import com.cycrilabs.vuestra.accounting.core.tags.entity.Tag;
import com.cycrilabs.vuestra.accounting.core.tags.entity.TaggableType;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class RulesServiceImpl implements RulesService {
    private static final LocalDate EARLIEST = LocalDate.of(1900, 1, 1);
    private static final LocalDate LATEST = LocalDate.of(9999, 12, 31);

    private final RulesRepository repository;
    private final RuleEngine engine;
    private final ReportsRepository reportsRepository;

    @Override
    public RuleDTO create(final SaveRuleDTO payload) {
        validate(payload);
        final Rule rule = new Rule();
        fill(rule, payload);
        repository.persist(rule);
        return toDTO(rule);
    }

    @Override
    public RuleDTO update(final UUID id, final SaveRuleDTO payload) throws DataNotFoundException {
        validate(payload);
        final Rule rule = repository.findById(id);
        // conditions and actions are replaced as a whole
        rule.getConditions().clear();
        rule.getActions().clear();
        repository.flush();
        fill(rule, payload);
        rule.getConditions().forEach(condition -> condition.setCreator(rule.getCreator()));
        rule.getActions().forEach(action -> action.setCreator(rule.getCreator()));
        return toDTO(rule);
    }

    @Override
    public void delete(final UUID id) throws DataNotFoundException {
        repository.remove(repository.findById(id));
    }

    @Override
    public ListDTO<RuleDTO> read() {
        final List<RuleDTO> data = repository.findAll().stream().map(this::toDTO).toList();
        return new ListDTO<>(data, Long.valueOf(data.size()));
    }

    @Override
    public RuleDTO read(final UUID id) throws DataNotFoundException {
        return toDTO(repository.findById(id));
    }

    @Override
    public RuleApplicationResultDTO apply(final UUID id, final ApplyRuleDTO payload)
            throws DataNotFoundException {
        final Rule rule = repository.findById(id);
        final boolean dryRun = payload != null && payload.isDryRun();
        final List<Transaction> transactions = reportsRepository.findFinalTransactions(
                rule.getEffectiveDate() == null ? EARLIEST : rule.getEffectiveDate(), LATEST);
        final Map<UUID, Set<UUID>> tags = reportsRepository.findTags(
                transactions.stream().map(Transaction::getId).toList(),
                TaggableType.TRANSACTION);

        int matched = 0;
        int changed = 0;
        final List<Condition> conditions = RuleEngine.conditions(rule);
        final List<Action> actions = RuleEngine.actions(rule);
        for (final Transaction transaction : transactions) {
            final RuleEvaluator.Facts facts = RuleEngine.facts(transaction,
                    transaction.getAccountId(), tags.getOrDefault(transaction.getId(), Set.of()));
            if (!RuleEvaluator.matches(conditions, facts)) {
                continue;
            }
            matched++;
            final List<Change> changes = dryRun
                                         ? RuleEvaluator.plan(actions, facts)
                                         : engine.evaluate(rule, transaction, facts);
            if (!changes.isEmpty()) {
                changed++;
                if (!dryRun) {
                    engine.record(transaction, List.of(new Applied(rule, changes)));
                }
            }
        }

        final RuleApplicationResultDTO result = new RuleApplicationResultDTO();
        result.setDryRun(dryRun);
        result.setMatched(matched);
        result.setChanged(changed);
        return result;
    }

    /**
     * Validates the structure and that all referenced records exist.
     */
    private void validate(final SaveRuleDTO payload) {
        final List<Condition> conditions = toConditions(payload.getConditions());
        final List<Action> actions = payload.getActions()
                .stream()
                .map(action -> new Action(action.getType(), action.getValue()))
                .toList();
        RuleDefinitionValidator.validate(conditions, actions);
        validateReferences(conditions);
        for (final Action action : actions) {
            switch (action.type()) {
                case SET_CATEGORY -> requireExists(Category.class, action.value(), "Category");
                case SET_MERCHANT -> requireExists(Merchant.class, action.value(), "Merchant");
                case ADD_TAG -> requireExists(Tag.class, action.value(), "Tag");
                default -> {
                    // no reference
                }
            }
        }
    }

    private void validateReferences(final List<Condition> conditions) {
        for (final Condition condition : conditions) {
            if (condition.operator() == RuleOperator.IS_EMPTY) {
                continue;
            }
            switch (condition.type()) {
                case CATEGORY -> requireExists(Category.class, condition.value(), "Category");
                case MERCHANT -> requireExists(Merchant.class, condition.value(), "Merchant");
                case ACCOUNT -> requireExists(Account.class, condition.value(), "Account");
                case COMPOUND -> validateReferences(condition.children());
                default -> {
                    // no reference
                }
            }
        }
    }

    private void requireExists(final Class<?> type, final String id, final String name) {
        if (!repository.exists(type, UUID.fromString(id))) {
            throw new InvalidRuleException(name + " " + id + " does not exist");
        }
    }

    private static List<Condition> toConditions(final List<RuleConditionDTO> conditions) {
        return conditions == null
               ? List.of()
               : conditions.stream()
                       .map(c -> new Condition(c.getType(), c.getOperator(), c.getValue(),
                               toConditions(c.getConditions())))
                       .toList();
    }

    private static void fill(final Rule rule, final SaveRuleDTO payload) {
        rule.setName(payload.getName());
        rule.setEffectiveDate(payload.getEffectiveDate());
        rule.setActive(payload.isActive());
        final int[] position = { 0 };
        payload.getConditions().forEach(c -> addCondition(rule, null, c, position));
        for (final RuleActionDTO dto : payload.getActions()) {
            final RuleAction action = new RuleAction();
            action.setRule(rule);
            action.setActionType(dto.getType());
            action.setValue(dto.getValue());
            action.setPosition(rule.getActions().size());
            rule.getActions().add(action);
        }
    }

    private static void addCondition(final Rule rule, final RuleCondition parent,
            final RuleConditionDTO dto, final int[] position) {
        final RuleCondition condition = new RuleCondition();
        condition.setRule(rule);
        condition.setParent(parent);
        condition.setConditionType(dto.getType());
        condition.setOperator(dto.getOperator());
        condition.setValue(dto.getValue());
        condition.setPosition(position[0]++);
        rule.getConditions().add(condition);
        if (dto.getConditions() != null) {
            dto.getConditions().forEach(child -> addCondition(rule, condition, child, position));
        }
    }

    private RuleDTO toDTO(final Rule rule) {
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
        final RuleDTO dto = new RuleDTO();
        dto.setId(rule.getId());
        dto.setName(rule.getName());
        dto.setResourceType(rule.getResourceType());
        dto.setEffectiveDate(rule.getEffectiveDate());
        dto.setActive(rule.isActive());
        dto.setConditions(roots.stream().map(root -> toDTO(root, children)).toList());
        dto.setActions(rule.getActions()
                .stream()
                .map(action -> {
                    final RuleActionDTO actionDTO = new RuleActionDTO();
                    actionDTO.setType(action.getActionType());
                    actionDTO.setValue(action.getValue());
                    return actionDTO;
                })
                .toList());
        dto.setCreator(rule.getCreator());
        dto.setCreated(rule.getCreated());
        dto.setUpdated(rule.getUpdated());
        return dto;
    }

    private static RuleConditionDTO toDTO(final RuleCondition condition,
            final Map<RuleCondition, List<RuleCondition>> children) {
        final RuleConditionDTO dto = new RuleConditionDTO();
        dto.setType(condition.getConditionType());
        dto.setOperator(condition.getOperator());
        dto.setValue(condition.getValue());
        final List<RuleCondition> nested = children.getOrDefault(condition, List.of());
        dto.setConditions(nested.isEmpty()
                          ? null
                          : nested.stream().map(child -> toDTO(child, children)).toList());
        return dto;
    }
}
