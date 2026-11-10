package com.cycrilabs.vuestra.business.identifiers.core.definitions.control;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.business.identifiers.api.definitions.boundary.BusinessIdentifierDefinitionsService;
import com.cycrilabs.vuestra.business.identifiers.api.definitions.boundary.InvalidIdentifierPatternException;
import com.cycrilabs.vuestra.business.identifiers.api.definitions.entity.BusinessIdentifierDefinitionDTO;
import com.cycrilabs.vuestra.business.identifiers.api.definitions.entity.CreateBusinessIdentifierDefinitionDTO;
import com.cycrilabs.vuestra.business.identifiers.core.definitions.boundary.BusinessIdentifierDefinitionsRepository;
import com.cycrilabs.vuestra.business.identifiers.core.definitions.entity.BusinessIdentifierDefinition;
import com.cycrilabs.vuestra.business.identifiers.core.identifiers.control.IdentifierPattern;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

import io.quarkus.security.Authenticated;

@RequiredArgsConstructor
@RequestScoped
public class BusinessIdentifierDefinitionsServiceImpl
        implements BusinessIdentifierDefinitionsService {
    private final BusinessIdentifierDefinitionsMapper mapper;
    private final BusinessIdentifierDefinitionsRepository repository;
    private final AuthenticatedUser authenticatedUser;
    private final RequestExecutionContext requestExecutionContext;

    @Authenticated
    @Override
    public BusinessIdentifierDefinitionDTO create(
            final CreateBusinessIdentifierDefinitionDTO payload)
            throws DuplicateEntityKeyException, InvalidIdentifierPatternException {
        final BusinessIdentifierDefinition existingDefinition =
                repository.getSingleResultOrNull(payload.getPatternId());
        if (existingDefinition != null) {
            throw new DuplicateEntityKeyException("Business identifier definition already exists");
        }

        final String pattern = IdentifierPattern.normalize(payload.getPattern());
        if (pattern.length() > CreateBusinessIdentifierDefinitionDTO.MAX_IDENTIFIER_LENGTH) {
            throw new InvalidIdentifierPatternException("The pattern is too long.");
        }
        IdentifierPattern.parse(pattern, payload.getFormat());
        payload.setPattern(pattern);

        payload.setCreator(authenticatedUser.getEmail());
        final BusinessIdentifierDefinition entity = mapper.fromDTO(payload);
        if (!requestExecutionContext.isValidateOnly()) {
            repository.persist(entity);
        }
        return mapper.toDTO(entity);
    }

    @Override
    public BusinessIdentifierDefinitionDTO read(final String patternId)
            throws DataNotFoundException {
        final BusinessIdentifierDefinition entity = repository.findByPatternId(patternId);
        return mapper.toDTO(entity);
    }

    @Override
    public void delete(final String patternId) throws DataNotFoundException {
        final BusinessIdentifierDefinition entity = repository.findByPatternId(patternId);
        repository.delete(entity);
    }
}
