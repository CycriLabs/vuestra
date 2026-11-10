package com.cycrilabs.vuestra.business.identifiers.api.definitions.boundary;

import com.cycrilabs.vuestra.business.identifiers.api.definitions.entity.BusinessIdentifierDefinitionDTO;
import com.cycrilabs.vuestra.business.identifiers.api.definitions.entity.CreateBusinessIdentifierDefinitionDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

public interface BusinessIdentifierDefinitionsService {
    /**
     * Creates a definition. A pattern without {@code <number>} gets {@code -<number>} appended.
     *
     * @throws InvalidIdentifierPatternException
     *         if the pattern or the number format cannot generate identifiers
     */
    BusinessIdentifierDefinitionDTO create(CreateBusinessIdentifierDefinitionDTO payload)
            throws DuplicateEntityKeyException, InvalidIdentifierPatternException;

    BusinessIdentifierDefinitionDTO read(String patternId) throws DataNotFoundException;

    void delete(String patternId) throws DataNotFoundException;
}
