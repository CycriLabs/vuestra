package com.cycrilabs.vuestra.business.identifiers.core.identifiers.control;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.business.identifiers.core.definitions.entity.BusinessIdentifierDefinition;
import com.cycrilabs.vuestra.business.identifiers.core.identifiers.entity.BusinessIdentifier;

@RequestScoped
public class IdentifierGenerator {
    public double nextNumber(final BusinessIdentifier businessIdentifier) {
        final BusinessIdentifierDefinition definition =
                businessIdentifier.getBusinessIdentifierDefinition();
        return businessIdentifier.getLast() + definition.getStep();
    }

    public double currentNumber(final BusinessIdentifier businessIdentifier) {
        return businessIdentifier.getLast();
    }

    public String generateIdentifier(final String pattern, final double number) {
        return pattern + "-" + number;
    }
}
