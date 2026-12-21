package com.cycrilabs.vuestra.accounting.core.rules.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleActionDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleActionType;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleConditionDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleConditionType;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleOperator;
import com.cycrilabs.vuestra.accounting.api.rules.entity.SaveRuleDTO;
import com.cycrilabs.vuestra.accounting.core.rules.entity.Rule;
import com.cycrilabs.vuestra.accounting.core.rules.entity.RuleAction;
import com.cycrilabs.vuestra.accounting.core.rules.entity.RuleCondition;

class RuleMapperTest {
    private final RuleMapper mapper = new RuleMapperImpl();

    private static RuleCondition condition(final Rule rule, final RuleCondition parent,
            final RuleConditionType type, final RuleOperator operator, final String value) {
        final RuleCondition condition = new RuleCondition();
        condition.setId(UUID.randomUUID());
        condition.setRule(rule);
        condition.setParent(parent);
        condition.setConditionType(type);
        condition.setOperator(operator);
        condition.setValue(value);
        condition.setPosition(rule.getConditions().size());
        rule.getConditions().add(condition);
        return condition;
    }

    @Test
    void nestsTheConditionsBelowTheirParents() {
        final Rule rule = new Rule();
        rule.setId(UUID.randomUUID());
        rule.setName("Groceries");
        rule.setEffectiveDate(LocalDate.of(2026, 1, 1));
        rule.setActive(true);
        condition(rule, null, RuleConditionType.NAME, RuleOperator.CONTAINS, "market");
        final RuleCondition compound =
                condition(rule, null, RuleConditionType.COMPOUND, RuleOperator.OR, null);
        condition(rule, compound, RuleConditionType.NAME, RuleOperator.CONTAINS, "rewe");
        condition(rule, compound, RuleConditionType.NAME, RuleOperator.CONTAINS, "edeka");
        final RuleAction action = new RuleAction();
        action.setRule(rule);
        action.setActionType(RuleActionType.SET_CATEGORY);
        action.setValue("category");
        rule.getActions().add(action);

        final RuleDTO dto = mapper.toDTO(rule);

        assertThat(dto.getId()).isEqualTo(rule.getId());
        assertThat(dto.getName()).isEqualTo("Groceries");
        assertThat(dto.getEffectiveDate()).isEqualTo(LocalDate.of(2026, 1, 1));
        assertThat(dto.isActive()).isTrue();
        assertThat(dto.getConditions()).extracting(RuleConditionDTO::getType)
                .containsExactly(RuleConditionType.NAME, RuleConditionType.COMPOUND);
        assertThat(dto.getConditions().get(0).getValue()).isEqualTo("market");
        assertThat(dto.getConditions().get(0).getConditions()).isNull();
        assertThat(dto.getConditions().get(1).getOperator()).isEqualTo(RuleOperator.OR);
        assertThat(dto.getConditions().get(1).getConditions()).extracting(
                RuleConditionDTO::getValue).containsExactly("rewe", "edeka");
        assertThat(dto.getActions()).singleElement().satisfies(actionDTO -> {
            assertThat(actionDTO.getType()).isEqualTo(RuleActionType.SET_CATEGORY);
            assertThat(actionDTO.getValue()).isEqualTo("category");
        });
    }

    @Test
    void replacesTheAttributesOfTheRule() {
        final Rule rule = new Rule();
        rule.setName("Groceries");
        rule.setEffectiveDate(LocalDate.of(2026, 1, 1));
        rule.setActive(true);
        final SaveRuleDTO save = new SaveRuleDTO();
        save.setName("Food");
        save.setActive(false);

        mapper.updateEntity(save, rule);

        assertThat(rule.getName()).isEqualTo("Food");
        assertThat(rule.getEffectiveDate()).isNull();
        assertThat(rule.isActive()).isFalse();
        assertThat(rule.getConditions()).isEmpty();
    }

    @Test
    void mapsActionsAndConditionsToTheirTypes() {
        final RuleActionDTO actionDTO = new RuleActionDTO();
        actionDTO.setType(RuleActionType.ADD_TAG);
        actionDTO.setValue("tag");
        final RuleConditionDTO conditionDTO = new RuleConditionDTO();
        conditionDTO.setType(RuleConditionType.COMPOUND);
        conditionDTO.setOperator(RuleOperator.AND);
        conditionDTO.setConditions(List.of(new RuleConditionDTO()));

        final RuleAction action = mapper.fromDTO(actionDTO);
        final RuleCondition condition = mapper.fromDTO(conditionDTO);

        assertThat(action.getActionType()).isEqualTo(RuleActionType.ADD_TAG);
        assertThat(action.getValue()).isEqualTo("tag");
        assertThat(condition.getConditionType()).isEqualTo(RuleConditionType.COMPOUND);
        assertThat(condition.getOperator()).isEqualTo(RuleOperator.AND);
        assertThat(condition.getValue()).isNull();
        assertThat(condition.getParent()).isNull();
    }
}
