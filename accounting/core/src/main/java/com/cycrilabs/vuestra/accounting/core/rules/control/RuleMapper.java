package com.cycrilabs.vuestra.accounting.core.rules.control;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleActionDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleConditionDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.SaveRuleDTO;
import com.cycrilabs.vuestra.accounting.core.rules.entity.Rule;
import com.cycrilabs.vuestra.accounting.core.rules.entity.RuleAction;
import com.cycrilabs.vuestra.accounting.core.rules.entity.RuleCondition;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface RuleMapper {
    @Mapping(source = "conditions", target = "conditions", qualifiedByName = "conditionTree")
    RuleDTO toDTO(final Rule entity);

    @BeanMapping(ignoreUnmappedSourceProperties = { "id", "rule", "position", "creator",
            "created", "updated" })
    @Mapping(source = "actionType", target = "type")
    RuleActionDTO toDTO(final RuleAction entity);

    /**
     * Maps a single condition without its nested conditions.
     */
    @BeanMapping(ignoreUnmappedSourceProperties = { "id", "rule", "parent", "position",
            "creator", "created", "updated" })
    @Mapping(source = "conditionType", target = "type")
    @Mapping(target = "conditions", ignore = true)
    RuleConditionDTO toDTO(final RuleCondition entity);

    /**
     * Nests the flat conditions of a rule below their parents; a condition without nested
     * conditions has {@code null} as conditions.
     */
    @Named("conditionTree")
    default List<RuleConditionDTO> toConditionTree(final List<RuleCondition> conditions) {
        final Map<RuleCondition, List<RuleCondition>> children = new HashMap<>();
        final List<RuleCondition> roots = new ArrayList<>();
        for (final RuleCondition condition : conditions) {
            if (condition.getParent() == null) {
                roots.add(condition);
            } else {
                children.computeIfAbsent(condition.getParent(), p -> new ArrayList<>())
                        .add(condition);
            }
        }
        return roots.stream().map(root -> toNestedDTO(root, children)).toList();
    }

    private RuleConditionDTO toNestedDTO(final RuleCondition condition,
            final Map<RuleCondition, List<RuleCondition>> children) {
        final RuleConditionDTO dto = toDTO(condition);
        final List<RuleCondition> nested = children.getOrDefault(condition, List.of());
        dto.setConditions(nested.isEmpty()
                          ? null
                          : nested.stream().map(child -> toNestedDTO(child, children)).toList());
        return dto;
    }

    /**
     * Replaces the attributes of the rule; the service replaces its conditions and actions.
     */
    @BeanMapping(ignoreByDefault = true,
            ignoreUnmappedSourceProperties = { "conditions", "actions" })
    @Mapping(source = "name", target = "name")
    @Mapping(source = "effectiveDate", target = "effectiveDate")
    @Mapping(source = "active", target = "active")
    void updateEntity(final SaveRuleDTO dto, @MappingTarget final Rule entity);

    /**
     * Maps an action; the service sets the rule and the position.
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "type", target = "actionType")
    @Mapping(source = "value", target = "value")
    RuleAction fromDTO(final RuleActionDTO dto);

    /**
     * Maps a single condition; the service sets the rule, the parent and the position and adds
     * the nested conditions.
     */
    @BeanMapping(ignoreByDefault = true, ignoreUnmappedSourceProperties = { "conditions" })
    @Mapping(source = "type", target = "conditionType")
    @Mapping(source = "operator", target = "operator")
    @Mapping(source = "value", target = "value")
    RuleCondition fromDTO(final RuleConditionDTO dto);
}
