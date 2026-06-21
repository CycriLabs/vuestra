package com.cycrilabs.vuestra.business.identifiers.core.identifiers.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.business.identifiers.api.identifiers.boundary.BusinessIdentifiersService;
import com.cycrilabs.vuestra.business.identifiers.core.identifiers.control.IdentifierGenerator;
import com.cycrilabs.vuestra.business.identifiers.core.identifiers.entity.BusinessIdentifier;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

@RequiredArgsConstructor
@RequestScoped
public class BusinessIdentifiersServiceImpl implements BusinessIdentifiersService {
    private final BusinessIdentifiersRepository repository;
    private final IdentifierGenerator generator;

    @Override
    public String create(final String patternId)
            throws DataNotFoundException, DuplicateEntityKeyException {
        BusinessIdentifier businessIdentifier = repository.read(patternId);
        double number;
        if (businessIdentifier == null) {
            businessIdentifier = repository.create(patternId);
            number = generator.currentNumber(businessIdentifier);
        } else {
            number = generator.nextNumber(businessIdentifier);
        }
        repository.updateNumber(businessIdentifier, number);
        return generator.generateIdentifier(
                businessIdentifier.getBusinessIdentifierDefinition().getPattern(), number);
    }

    @Override
    public String read(final String patternId) throws DataNotFoundException {
        final BusinessIdentifier businessIdentifier = repository.read(patternId);
        if (businessIdentifier == null) {
            throw new DataNotFoundException(
                    "Business identifier definition with ID \"" + patternId
                            + "\" is not yet initialized.");
        }
        return generator.generateIdentifier(
                businessIdentifier.getBusinessIdentifierDefinition().getPattern(),
                generator.currentNumber(businessIdentifier));
    }
}
