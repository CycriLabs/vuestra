package com.cycrilabs.vuestra.accounting.core.rules.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleResourceType;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Rule that enriches transactions: if all top-level conditions match, all actions are applied.
 */
@Getter
@Setter
@Entity
@Table(name = "rules")
@NamedQuery(name = Rule.FIND_ALL, query = "SELECT r FROM Rule r ORDER BY r.created")
@NamedQuery(name = Rule.FIND_ACTIVE, query = """
        SELECT r FROM Rule r
        WHERE r.active = true AND r.resourceType = :resourceType
        ORDER BY r.created""")
public class Rule extends BaseEntity {
    public static final String FIND_ALL = "Rule.findAll";
    public static final String FIND_ACTIVE = "Rule.findActive";

    @NotNull
    private String name;
    @NotNull
    @Enumerated(EnumType.STRING)
    private RuleResourceType resourceType = RuleResourceType.TRANSACTION;
    private LocalDate effectiveDate;
    private boolean active;
    /**
     * All conditions of the rule, including nested ones.
     */
    @OneToMany(mappedBy = "rule", fetch = FetchType.LAZY, cascade = CascadeType.ALL,
            orphanRemoval = true)
    @OrderBy("position")
    private List<RuleCondition> conditions = new ArrayList<>();
    @OneToMany(mappedBy = "rule", fetch = FetchType.LAZY, cascade = CascadeType.ALL,
            orphanRemoval = true)
    @OrderBy("position")
    private List<RuleAction> actions = new ArrayList<>();
}
