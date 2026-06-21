package com.cycrilabs.vuestra.accounting.core.institutions.control;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.institutions.boundary.InstitutionsService;
import com.cycrilabs.vuestra.accounting.api.institutions.entity.CreateInstitutionDTO;
import com.cycrilabs.vuestra.accounting.api.institutions.entity.InstitutionDTO;
import com.cycrilabs.vuestra.accounting.api.institutions.entity.UpdateInstitutionDTO;
import com.cycrilabs.vuestra.accounting.core.institutions.boundary.InstitutionsRepository;
import com.cycrilabs.vuestra.accounting.core.institutions.entity.Institution;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class InstitutionsServiceImpl implements InstitutionsService {
    private final InstitutionsRepository repository;
    private final InstitutionMapper mapper;

    @Override
    public InstitutionDTO create(final CreateInstitutionDTO payload) {
        final Institution entity = mapper.fromDTO(payload);
        repository.persist(entity);
        return mapper.toDTO(entity);
    }

    public ListDTO<InstitutionDTO> readAll() {
        final List<InstitutionDTO> result = repository.findAll()
                .map(mapper::toDTO)
                .toList();
        return new ListDTO<>(result, Long.valueOf(result.size()));
    }

    public Map<UUID, InstitutionDTO> readAllAsMap() {
        return repository.findAll()
                .map(mapper::toDTO)
                .collect(Collectors.toMap(InstitutionDTO::getId, Function.identity()));
    }

    @Override
    public ListDTO<InstitutionDTO> read(final PageRequestDTO listRequestParam) {
        final List<InstitutionDTO> result =
                repository.find(listRequestParam.getTop(), listRequestParam.getSkip())
                        .map(mapper::toDTO)
                        .toList();
        final Long count = repository.count();
        return new ListDTO<>(result, count);
    }

    @Override
    public InstitutionDTO read(final UUID id) throws DataNotFoundException {
        final Institution entity = repository.findById(id);
        return mapper.toDTO(entity);
    }

    @Override
    public void update(final UUID id, final UpdateInstitutionDTO payload)
            throws DataNotFoundException {
        final Institution entity = repository.findById(id);
        mapper.patchDTO(payload, entity);
    }
}
