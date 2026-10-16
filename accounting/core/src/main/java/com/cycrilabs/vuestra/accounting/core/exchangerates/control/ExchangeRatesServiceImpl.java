package com.cycrilabs.vuestra.accounting.core.exchangerates.control;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.boundary.ExchangeRatesService;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSource;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRatesFilterDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.InvalidExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.core.exchangerates.boundary.ExchangeRatesRepository;
import com.cycrilabs.vuestra.accounting.core.exchangerates.entity.ExchangeRate;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class ExchangeRatesServiceImpl implements ExchangeRatesService {
    private final ExchangeRatesRepository repository;
    private final ExchangeRateMapper mapper;
    private final RequestExecutionContext requestExecutionContext;

    /**
     * The rule is checked before anything is written, so a violation does not mark the
     * transaction for rollback. Within the transaction of a calling process, the process can then
     * report the violation as validation error instead of failing to commit.
     */
    @Override
    @Transactional(dontRollbackOn = InvalidExchangeRateException.class)
    public ExchangeRateDTO set(final SetExchangeRateDTO payload) {
        ExchangeRateValidator.validate(payload);
        final Optional<ExchangeRate> existing = repository.findByPairAndDate(
                payload.getFromCurrency(), payload.getToCurrency(), payload.getDate());
        if (requestExecutionContext.isValidateOnly()) {
            // the existing rate is managed, so the result is built from a copy
            final ExchangeRate result = mapper.fromDTO(payload);
            existing.ifPresent(rate -> result.setId(rate.getId()));
            result.setSource(ExchangeRateSource.MANUAL);
            return mapper.toDTO(result);
        }

        final ExchangeRate rate = existing.orElseGet(() -> mapper.fromDTO(payload));
        rate.setRate(payload.getRate());
        rate.setSource(ExchangeRateSource.MANUAL);
        if (rate.getId() == null) {
            repository.persist(rate);
        }
        return mapper.toDTO(rate);
    }

    @Override
    @Transactional(dontRollbackOn = InvalidExchangeRateException.class)
    public ListDTO<ExchangeRateDTO> read(final ExchangeRatesFilterDTO filter) {
        ExchangeRateValidator.validate(filter);
        final List<ExchangeRateDTO> data = repository.findByFilter(filter)
                .stream()
                .map(mapper::toDTO)
                .toList();
        return new ListDTO<>(data, repository.countByFilter(filter));
    }

    @Override
    public ExchangeRateDTO read(final UUID id) throws DataNotFoundException {
        return mapper.toDTO(repository.findById(id));
    }

    @Override
    public void delete(final UUID id) throws DataNotFoundException {
        final ExchangeRate rate = repository.findById(id);
        if (!requestExecutionContext.isValidateOnly()) {
            repository.remove(rate);
        }
    }
}
