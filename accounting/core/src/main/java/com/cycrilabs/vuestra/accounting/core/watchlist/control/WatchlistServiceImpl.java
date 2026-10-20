package com.cycrilabs.vuestra.accounting.core.watchlist.control;

import java.text.MessageFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.watchlist.boundary.WatchlistService;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.AddWatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.core.investments.boundary.InvestmentsRepository;
import com.cycrilabs.vuestra.accounting.core.investments.control.SecurityMapper;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.accounting.core.investments.entity.SecurityPrice;
import com.cycrilabs.vuestra.accounting.core.watchlist.boundary.WatchlistRepository;
import com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistEntry;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class WatchlistServiceImpl implements WatchlistService {
    private final WatchlistRepository repository;
    private final InvestmentsRepository investmentsRepository;
    private final WatchlistEntryMapper mapper;
    private final SecurityMapper securityMapper;

    @Override
    public ListDTO<WatchlistEntryDTO> read() {
        final List<WatchlistEntry> entries = repository.findAll();
        final Map<UUID, SecurityPrice> latestPrices = investmentsRepository.findLatestPrices(
                entries.stream().map(entry -> entry.getSecurity().getId()).toList());
        final List<WatchlistEntryDTO> data = entries.stream()
                .map(entry -> toDTO(entry, latestPrices.get(entry.getSecurity().getId())))
                .toList();
        return new ListDTO<>(data, Long.valueOf(data.size()));
    }

    @Override
    public WatchlistEntryDTO add(final AddWatchlistEntryDTO payload)
            throws DataNotFoundException {
        final Security security = investmentsRepository.findSecurity(payload.getSecurityId());
        final WatchlistEntry entry = repository.findBySecurity(security.getId())
                .orElseGet(() -> {
                    final WatchlistEntry created = new WatchlistEntry();
                    created.setSecurity(security);
                    repository.persist(created);
                    return created;
                });
        return toDTO(entry,
                investmentsRepository.findLatestPrices(List.of(security.getId()))
                        .get(security.getId()));
    }

    @Override
    public void remove(final UUID securityId) throws DataNotFoundException {
        final WatchlistEntry entry = repository.findBySecurity(securityId)
                .orElseThrow(() -> new DataNotFoundException(MessageFormat.format(
                        "The security with given ID \"{0}\" is not on the watchlist",
                        securityId)));
        repository.remove(entry);
    }

    private WatchlistEntryDTO toDTO(final WatchlistEntry entry, final SecurityPrice latestPrice) {
        return mapper.toDTO(entry, securityMapper.toDTO(entry.getSecurity(), latestPrice));
    }
}
