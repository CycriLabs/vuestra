package com.cycrilabs.vuestra.accounting.api.merchants.boundary;

import java.util.Map;
import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.merchants.entity.CreateMerchantDTO;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.MerchantDTO;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.UpdateMerchantDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface MerchantsService {
    MerchantDTO create(CreateMerchantDTO payload);

    ListDTO<MerchantDTO> read(PageRequestDTO pageRequest);

    MerchantDTO read(UUID id) throws DataNotFoundException;

    void update(UUID id, UpdateMerchantDTO payload) throws DataNotFoundException;

    Map<UUID, MerchantDTO> readAllAsMap();
}

