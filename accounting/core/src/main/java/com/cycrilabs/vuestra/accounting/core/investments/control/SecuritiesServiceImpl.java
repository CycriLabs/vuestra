package com.cycrilabs.vuestra.accounting.core.investments.control;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.boundary.SecuritiesService;
import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateSecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.InvalidInvestmentException;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SetSecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.UpdateSecurityDTO;
import com.cycrilabs.vuestra.accounting.core.balances.control.AccountBalanceSync;
import com.cycrilabs.vuestra.accounting.core.investments.boundary.InvestmentsRepository;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.accounting.core.investments.entity.SecurityPrice;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class SecuritiesServiceImpl implements SecuritiesService {
    private final InvestmentsRepository repository;
    private final AccountBalanceSync balanceSync;

    @Override
    public SecurityDTO create(final CreateSecurityDTO payload) {
        final String ticker = payload.getTicker().trim().toUpperCase(Locale.ROOT);
        if (repository.findSecurityByIdentity(ticker, payload.getExchangeOperatingMic())
                .isPresent()) {
            throw new InvalidInvestmentException("A security with ticker " + ticker
                    + " already exists on this exchange");
        }
        final Security security = new Security();
        security.setTicker(ticker);
        security.setName(payload.getName());
        security.setExchangeOperatingMic(payload.getExchangeOperatingMic());
        security.setCountryCode(payload.getCountryCode());
        security.setCurrency(payload.getCurrency());
        repository.persist(security);
        return toDTO(security);
    }

    @Override
    public void update(final UUID id, final UpdateSecurityDTO payload)
            throws DataNotFoundException {
        final Security security = repository.findSecurity(id);
        if (payload.getName() != null) {
            security.setName(payload.getName());
        }
        if (payload.getCountryCode() != null) {
            security.setCountryCode(payload.getCountryCode());
        }
    }

    @Override
    public ListDTO<SecurityDTO> read(final String search) {
        final String text = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        final List<SecurityDTO> data = repository.findAllSecurities()
                .stream()
                .filter(security -> text.isEmpty()
                        || security.getTicker().toLowerCase(Locale.ROOT).contains(text)
                        || security.getName().toLowerCase(Locale.ROOT).contains(text))
                .map(SecuritiesServiceImpl::toDTO)
                .toList();
        return new ListDTO<>(data, Long.valueOf(data.size()));
    }

    @Override
    public SecurityDTO read(final UUID id) throws DataNotFoundException {
        return toDTO(repository.findSecurity(id));
    }

    @Override
    public SecurityPriceDTO setPrice(final UUID securityId, final SetSecurityPriceDTO payload)
            throws DataNotFoundException {
        final Security security = repository.findSecurity(securityId);
        final SecurityPrice price = repository.findPrice(security, payload.getDate())
                .orElseGet(() -> {
                    final SecurityPrice created = new SecurityPrice();
                    created.setSecurity(security);
                    created.setDate(payload.getDate());
                    created.setCurrency(security.getCurrency());
                    return created;
                });
        price.setPrice(payload.getPrice());
        if (price.getId() == null) {
            repository.persist(price);
        }

        // the market value of all accounts holding the security changes from the price date on
        repository.findAccountsTrading(security)
                .stream()
                .sorted()
                .forEach(accountId -> balanceSync.recalculate(accountId, payload.getDate()));
        return toDTO(price);
    }

    @Override
    public ListDTO<SecurityPriceDTO> readPrices(final UUID securityId, final LocalDate startDate,
            final LocalDate endDate) throws DataNotFoundException {
        final Security security = repository.findSecurity(securityId);
        final List<SecurityPriceDTO> data = repository.findPrices(List.of(security.getId()))
                .stream()
                .filter(price -> startDate == null || !price.getDate().isBefore(startDate))
                .filter(price -> endDate == null || !price.getDate().isAfter(endDate))
                .map(SecuritiesServiceImpl::toDTO)
                .toList();
        return new ListDTO<>(data, Long.valueOf(data.size()));
    }

    static SecurityDTO toDTO(final Security security) {
        final SecurityDTO dto = new SecurityDTO();
        dto.setId(security.getId());
        dto.setTicker(security.getTicker());
        dto.setName(security.getName());
        dto.setExchangeOperatingMic(security.getExchangeOperatingMic());
        dto.setCountryCode(security.getCountryCode());
        dto.setCurrency(security.getCurrency());
        dto.setCreator(security.getCreator());
        dto.setCreated(security.getCreated());
        dto.setUpdated(security.getUpdated());
        return dto;
    }

    private static SecurityPriceDTO toDTO(final SecurityPrice price) {
        final SecurityPriceDTO dto = new SecurityPriceDTO();
        dto.setSecurityId(price.getSecurity().getId());
        dto.setDate(price.getDate());
        dto.setPrice(price.getPrice());
        dto.setCurrency(price.getCurrency());
        return dto;
    }
}
