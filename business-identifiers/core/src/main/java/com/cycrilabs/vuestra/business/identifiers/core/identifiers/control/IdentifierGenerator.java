package com.cycrilabs.vuestra.business.identifiers.core.identifiers.control;

import java.math.BigDecimal;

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

    /**
     * The pattern and the number, e.g. "asdf-8". Whole numbers have no decimals, as the counter
     * is stored as a double.
     */
    public String generateIdentifier(final String pattern, final double number) {
        return pattern + "-" + format(number);
    }

    private static String format(final double number) {
        return BigDecimal.valueOf(number).stripTrailingZeros().toPlainString();
    }
}
