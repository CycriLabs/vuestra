package com.cycrilabs.vuestra.accounting.core.rules.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleConditionType;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleOperator;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Condition of a rule; conditions of a compound condition reference it as parent.
 */
@Getter
@Setter
@Entity
@Table(name = "rule_conditions")
public class RuleCondition extends BaseEntity {
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rule_id", foreignKey = @ForeignKey(name = "fk_rule_conditions_rule"))
    private Rule rule;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id", foreignKey = @ForeignKey(name = "fk_rule_conditions_parent"))
    private RuleCondition parent;
    @NotNull
    @Enumerated(EnumType.STRING)
    private RuleConditionType conditionType;
    @NotNull
    @Enumerated(EnumType.STRING)
    private RuleOperator operator;
    private String value;
    /**
     * Order of the condition within the rule.
     */
    private int position;
}
