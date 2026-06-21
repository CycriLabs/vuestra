package com.cycrilabs.vuestra.business.identifiers.api.identifiers.boundary;

import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

public interface BusinessIdentifiersService {
    String create(String patternId) throws DataNotFoundException, DuplicateEntityKeyException;

    String read(String patternId) throws DataNotFoundException;
}
