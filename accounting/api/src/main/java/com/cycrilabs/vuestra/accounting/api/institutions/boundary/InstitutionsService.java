package com.cycrilabs.vuestra.accounting.api.institutions.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.institutions.entity.CreateInstitutionDTO;
import com.cycrilabs.vuestra.accounting.api.institutions.entity.InstitutionDTO;
import com.cycrilabs.vuestra.accounting.api.institutions.entity.UpdateInstitutionDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface InstitutionsService {
    InstitutionDTO create(CreateInstitutionDTO payload);

    ListDTO<InstitutionDTO> read(PageRequestDTO build);

    InstitutionDTO read(UUID id) throws DataNotFoundException;

    void update(UUID id, UpdateInstitutionDTO payload) throws DataNotFoundException;
}

