package com.cycrilabs.vuestra.accounting.api.rules.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.rules.entity.ApplyRuleDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleApplicationResultDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.SaveRuleDTO;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface RulesService {
    RuleDTO create(SaveRuleDTO payload);

    RuleDTO update(UUID id, SaveRuleDTO payload) throws DataNotFoundException;

    void delete(UUID id) throws DataNotFoundException;

    ListDTO<RuleDTO> read();

    RuleDTO read(UUID id) throws DataNotFoundException;

    /**
     * Applies the rule to the existing final transactions of the accounts the context may change,
     * regardless of whether it is active.
     */
    RuleApplicationResultDTO apply(UUID id, ApplyRuleDTO payload, AccessContext context)
            throws DataNotFoundException;
}
