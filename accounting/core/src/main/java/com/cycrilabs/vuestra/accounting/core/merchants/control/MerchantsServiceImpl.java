package com.cycrilabs.vuestra.accounting.core.merchants.control;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.merchants.boundary.MerchantsService;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.CreateMerchantDTO;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.MerchantDTO;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.UpdateMerchantDTO;
import com.cycrilabs.vuestra.accounting.core.merchants.boundary.MerchantsRepository;
import com.cycrilabs.vuestra.accounting.core.merchants.entity.Merchant;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class MerchantsServiceImpl implements MerchantsService {
    private final MerchantsRepository repository;
    private final MerchantMapper mapper;

    @Override
    public MerchantDTO create(final CreateMerchantDTO payload) {
        final Merchant entity = mapper.fromDTO(payload);
        repository.persist(entity);
        return mapper.toDTO(entity);
    }

    public ListDTO<MerchantDTO> readAll() {
        final List<MerchantDTO> result = repository.findAll()
                .map(mapper::toDTO)
                .toList();
        return new ListDTO<>(result, Long.valueOf(result.size()));
    }

    @Override
    public Map<UUID, MerchantDTO> readAllAsMap() {
        return repository.findAll()
                .map(mapper::toDTO)
                .collect(Collectors.toMap(MerchantDTO::getId, Function.identity()));
    }

    @Override
    public ListDTO<MerchantDTO> read(final PageRequestDTO listRequestParam) {
        final List<MerchantDTO> result =
                repository.find(listRequestParam.getTop(), listRequestParam.getSkip())
                        .map(mapper::toDTO)
                        .toList();
        final Long count = repository.count();
        return new ListDTO<>(result, count);
    }

    @Override
    public MerchantDTO read(final UUID id) throws DataNotFoundException {
        final Merchant entity = repository.findById(id);
        return mapper.toDTO(entity);
    }

    @Override
    public void update(final UUID id, final UpdateMerchantDTO payload)
            throws DataNotFoundException {
        final Merchant entity = repository.findById(id);
        mapper.patchDTO(payload, entity);
    }
}
