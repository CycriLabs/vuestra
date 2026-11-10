package com.cycrilabs.vuestra.business.identifiers.core.identifiers.boundary;

import java.time.Clock;
import java.time.LocalDate;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

import com.cycrilabs.vuestra.business.identifiers.api.definitions.boundary.InvalidIdentifierPatternException;
import com.cycrilabs.vuestra.business.identifiers.api.identifiers.boundary.BusinessIdentifiersService;
import com.cycrilabs.vuestra.business.identifiers.core.definitions.boundary.BusinessIdentifierDefinitionsRepository;
import com.cycrilabs.vuestra.business.identifiers.core.definitions.entity.BusinessIdentifierDefinition;
import com.cycrilabs.vuestra.business.identifiers.core.identifiers.control.IdentifierPattern;
import com.cycrilabs.vuestra.business.identifiers.core.identifiers.entity.BusinessIdentifier;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequestScoped
public class BusinessIdentifiersServiceImpl implements BusinessIdentifiersService {
    private final BusinessIdentifierDefinitionsRepository definitionsRepository;
    private final BusinessIdentifiersRepository repository;
    private final Clock clock;

    @Inject
    public BusinessIdentifiersServiceImpl(
            final BusinessIdentifierDefinitionsRepository definitionsRepository,
            final BusinessIdentifiersRepository repository) {
        this(definitionsRepository, repository, Clock.systemDefaultZone());
    }

    BusinessIdentifiersServiceImpl(
            final BusinessIdentifierDefinitionsRepository definitionsRepository,
            final BusinessIdentifiersRepository repository, final Clock clock) {
        this.definitionsRepository = definitionsRepository;
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    public String create(final String patternId) throws DataNotFoundException {
        final BusinessIdentifierDefinition definition =
                definitionsRepository.findByPatternId(patternId);
        final IdentifierPattern pattern = patternOf(definition);
        final LocalDate today = LocalDate.now(clock);
        final long number = repository.next(definition, pattern.period(today), today);
        return pattern.render(number, today);
    }

    @Override
    public String read(final String patternId) throws DataNotFoundException {
        final BusinessIdentifier businessIdentifier = repository.read(patternId);
        if (businessIdentifier == null) {
            throw new DataNotFoundException(
                    "Business identifier definition with ID \"" + patternId
                            + "\" is not yet initialized.");
        }
        final LocalDate issued = businessIdentifier.getIssued() != null
                ? businessIdentifier.getIssued()
                : LocalDate.now(clock);
        return patternOf(businessIdentifier.getBusinessIdentifierDefinition())
                .render(businessIdentifier.getLast(), issued);
    }

    private static IdentifierPattern patternOf(final BusinessIdentifierDefinition definition) {
        try {
            return IdentifierPattern.parse(definition.getPattern(), definition.getFormat());
        } catch (final InvalidIdentifierPatternException e) {
            // definitions are validated when they are created
            throw new IllegalStateException(e.getMessage(), e);
        }
    }
}
