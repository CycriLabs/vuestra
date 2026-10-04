package com.cycrilabs.vuestra.accounting.core.exchangerates.control;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.boundary.ExchangeRatesService;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRatesFilterDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.InvalidExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.core.exchangerates.boundary.ExchangeRatesRepository;
import com.cycrilabs.vuestra.accounting.core.exchangerates.entity.ExchangeRate;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class ExchangeRatesServiceImpl implements ExchangeRatesService {
    private final ExchangeRatesRepository repository;
    private final ExchangeRateMapper mapper;

    @Override
    public ExchangeRateDTO set(final SetExchangeRateDTO payload) {
        if (payload.getFromCurrency().equals(payload.getToCurrency())) {
            throw new InvalidExchangeRateException(
                    "An exchange rate needs two different currencies");
        }
        final ExchangeRate rate = repository.findByPairAndDate(payload.getFromCurrency(),
                        payload.getToCurrency(), payload.getDate())
                .orElseGet(() -> {
                    final ExchangeRate created = new ExchangeRate();
                    created.setFromCurrency(payload.getFromCurrency());
                    created.setToCurrency(payload.getToCurrency());
                    created.setDate(payload.getDate());
                    return created;
                });
        rate.setRate(payload.getRate());
        if (rate.getId() == null) {
            repository.persist(rate);
        }
        return mapper.toDTO(rate);
    }

    @Override
    public ListDTO<ExchangeRateDTO> read(final ExchangeRatesFilterDTO filter) {
        final List<ExchangeRateDTO> all = repository.findAll()
                .stream()
                .filter(rate -> filter.getFromCurrency() == null
                        || filter.getFromCurrency().equals(rate.getFromCurrency()))
                .filter(rate -> filter.getToCurrency() == null
                        || filter.getToCurrency().equals(rate.getToCurrency()))
                .map(mapper::toDTO)
                .toList();
        final int skip = Math.min(filter.getSkip().intValue(), all.size());
        final int top = filter.getTop().intValue() > 0 ? filter.getTop().intValue() : all.size();
        return new ListDTO<>(all.subList(skip, Math.min(skip + top, all.size())),
                Long.valueOf(all.size()));
    }

    @Override
    public ExchangeRateDTO read(final UUID id) throws DataNotFoundException {
        return mapper.toDTO(repository.findById(id));
    }

    @Override
    public void delete(final UUID id) throws DataNotFoundException {
        repository.remove(repository.findById(id));
    }
}
