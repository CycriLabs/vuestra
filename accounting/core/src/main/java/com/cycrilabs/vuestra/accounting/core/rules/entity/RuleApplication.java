package com.cycrilabs.vuestra.accounting.core.rules.entity;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Log of the changes a rule made to an entry, so that automatic changes stay explainable. The
 * creation time is the time of the application.
 */
@Getter
@Setter
@Entity
@Table(name = "rule_applications")
@NamedQuery(name = RuleApplication.DETACH_RULE,
        query = "UPDATE RuleApplication a SET a.ruleId = null WHERE a.ruleId = :ruleId")
public class RuleApplication extends BaseEntity {
    public static final String DETACH_RULE = "RuleApplication.detachRule";

    /**
     * The rule; {@code null} if the rule was deleted.
     */
    private UUID ruleId;
    @NotNull
    private String ruleName;
    @NotNull
    private UUID entryId;
    /**
     * The changes as JSON array of {@code {attribute, from, to}} objects.
     */
    @NotNull
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    private String changes;
}
