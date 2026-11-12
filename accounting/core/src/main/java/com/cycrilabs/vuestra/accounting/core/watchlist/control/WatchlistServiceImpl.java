package com.cycrilabs.vuestra.accounting.core.watchlist.control;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.boundary.WatchlistService;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.AddWatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistEntryGroupsDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistEntryNotesDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.core.investments.boundary.InvestmentsRepository;
import com.cycrilabs.vuestra.accounting.core.investments.control.SecurityMapper;
import com.cycrilabs.vuestra.accounting.core.investments.control.SecurityPriceSynchronizer;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.accounting.core.investments.entity.SecurityPrice;
import com.cycrilabs.vuestra.accounting.core.marketdata.boundary.MarketDataRepository;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.SecurityFundamentalsMapper;
import com.cycrilabs.vuestra.accounting.core.marketdata.entity.SecurityFundamentals;
import com.cycrilabs.vuestra.accounting.core.securityicons.control.SecurityIcons;
import com.cycrilabs.vuestra.accounting.core.watchlist.boundary.WatchlistRepository;
import com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistEntry;
import com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistGroup;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class WatchlistServiceImpl implements WatchlistService {
    private final WatchlistRepository repository;
    private final InvestmentsRepository investmentsRepository;
    private final MarketDataRepository marketDataRepository;
    private final SecurityPriceSynchronizer synchronizer;
    private final WatchlistConfig config;
    private final WatchlistEntryMapper mapper;
    private final WatchlistGroupMapper groupMapper;
    private final SecurityMapper securityMapper;
    private final SecurityFundamentalsMapper fundamentalsMapper;
    private final SecurityIcons icons;

    @Override
    public WatchlistDTO read() {
        final List<WatchlistEntry> entries = repository.findAll();
        final List<UUID> securityIds = entries.stream()
                .map(entry -> entry.getSecurity().getId())
                .toList();
        final Map<UUID, SecurityPrice> latestPrices =
                investmentsRepository.findLatestPrices(securityIds);
        final Map<UUID, SecurityFundamentals> fundamentals =
                marketDataRepository.findFundamentals(securityIds);
        final LocalDate today = LocalDate.now();
        final Map<UUID, Boolean> hasIcons = icons.availability(securityIds);
        final List<WatchlistEntryDTO> data = entries.stream()
                .map(entry -> toDTO(entry, latestPrices.get(entry.getSecurity().getId()),
                        fundamentals.get(entry.getSecurity().getId()),
                        hasIcons.get(entry.getSecurity().getId()), today))
                .toList();
        final LocalDateTime runLastSuccessAt = synchronizer.current()
                .map(SecurityPriceSyncDTO::getLastSuccessAt)
                .orElse(null);
        final Map<UUID, Long> entryCounts = WatchlistGroups.countEntries(entries);
        final List<WatchlistGroupDTO> groups = repository.findGroups().stream()
                .map(group -> groupMapper.toDTO(group,
                        entryCounts.getOrDefault(group.getId(), 0L)))
                .toList();
        return new WatchlistDTO(data, WatchlistPricePolicy.lastSuccessfulSyncAt(
                runLastSuccessAt, ZoneId.systemDefault(), entries.stream()
                        .map(entry -> entry.getSecurity().getPriceSyncLastSuccessAt())
                        .toList()), groups);
    }

    @Override
    public WatchlistEntryDTO readEntry(final UUID securityId) throws DataNotFoundException {
        return toDTO(findEntry(securityId));
    }

    @Override
    public WatchlistEntryDTO add(final AddWatchlistEntryDTO payload)
            throws DataNotFoundException {
        final Security security = investmentsRepository.findSecurity(payload.getSecurityId());
        final Optional<WatchlistEntry> existing = repository.findBySecurity(security.getId());
        final WatchlistEntry entry;
        if (existing.isPresent()) {
            entry = existing.get();
        } else {
            entry = new WatchlistEntry();
            entry.setSecurity(security);
            if (payload.getGroupIds() != null) {
                entry.setGroups(WatchlistGroups.resolve(repository.findGroups(),
                        payload.getGroupIds()));
            }
            WatchlistNotes.apply(entry, payload.getNotes(), LocalDateTime.now());
            repository.persist(entry);
        }
        return toDTO(entry);
    }

    @Override
    public WatchlistEntryDTO updateGroups(final UUID securityId,
            final UpdateWatchlistEntryGroupsDTO payload) throws DataNotFoundException {
        final WatchlistEntry entry = findEntry(securityId);
        final Set<WatchlistGroup> groups =
                WatchlistGroups.resolve(repository.findGroups(), payload.getGroupIds());
        entry.getGroups().retainAll(groups);
        entry.getGroups().addAll(groups);
        return toDTO(entry);
    }

    @Override
    public WatchlistEntryDTO updateNotes(final UUID securityId,
            final UpdateWatchlistEntryNotesDTO payload) throws DataNotFoundException {
        final WatchlistEntry entry = findEntry(securityId);
        WatchlistNotes.apply(entry, payload.getNotes(), LocalDateTime.now());
        return toDTO(entry);
    }

    @Override
    public void remove(final UUID securityId) throws DataNotFoundException {
        repository.remove(findEntry(securityId));
    }

    private WatchlistEntry findEntry(final UUID securityId) throws DataNotFoundException {
        return repository.findBySecurity(securityId)
                .orElseThrow(() -> new DataNotFoundException(MessageFormat.format(
                        "The security with given ID \"{0}\" is not on the watchlist",
                        securityId)));
    }

    private WatchlistEntryDTO toDTO(final WatchlistEntry entry) {
        final UUID securityId = entry.getSecurity().getId();
        return toDTO(entry,
                investmentsRepository.findLatestPrices(List.of(securityId)).get(securityId),
                marketDataRepository.findFundamentals(securityId).orElse(null),
                icons.availability(securityId), LocalDate.now());
    }

    private WatchlistEntryDTO toDTO(final WatchlistEntry entry, final SecurityPrice latestPrice,
            final SecurityFundamentals fundamentals, final Boolean hasIcon,
            final LocalDate today) {
        final SecurityDTO security = securityMapper.toDTO(entry.getSecurity(), latestPrice);
        security.setHasIcon(hasIcon);
        return mapper.toDTO(entry, security,
                mapper.toPriceDTO(latestPrice, latestPrice != null && WatchlistPricePolicy.isStale(
                        latestPrice.getDate(), today, config.priceStaleAfterDays())),
                fundamentals == null ? null : fundamentalsMapper.toDTO(fundamentals));
    }
}
