package com.cycrilabs.vuestra.accounting.core.investments.control;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.event.Event;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.boundary.SecuritiesService;
import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateSecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.InvalidInvestmentException;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityIconDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SetProviderSecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SetSecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.UpdateSecurityDTO;
import com.cycrilabs.vuestra.accounting.core.balances.control.AccountBalanceSync;
import com.cycrilabs.vuestra.accounting.core.investments.boundary.InvestmentsRepository;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.accounting.core.investments.entity.SecurityPrice;
import com.cycrilabs.vuestra.accounting.core.securityicons.control.SecurityIcons;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class SecuritiesServiceImpl implements SecuritiesService {
    private final InvestmentsRepository repository;
    private final AccountBalanceSync balanceSync;
    private final SecurityMapper mapper;
    private final SecurityIcons icons;
    private final Event<SecurityCreated> securityCreated;
    private final RequestExecutionContext requestExecutionContext;

    /**
     * The rules are checked before anything is written, so a violated rule does not mark the
     * transaction for rollback. Within the transaction of a calling process, the process can then
     * report the violation as validation error instead of failing to commit.
     */
    @Override
    @Transactional(dontRollbackOn = InvalidInvestmentException.class)
    public SecurityDTO create(final CreateSecurityDTO payload) {
        final String ticker = payload.getTicker().trim().toUpperCase(Locale.ROOT);
        if (repository.findSecurityByIdentity(ticker, payload.getExchangeOperatingMic())
                .isPresent()) {
            throw new InvalidInvestmentException("A security with ticker " + ticker
                    + " already exists on this exchange");
        }
        validateIsin(payload.getIsin(), null);
        final Security security = new Security();
        security.setTicker(ticker);
        security.setName(payload.getName());
        security.setExchangeOperatingMic(payload.getExchangeOperatingMic());
        security.setCountryCode(payload.getCountryCode());
        security.setCurrency(payload.getCurrency());
        security.setIsin(emptyToNull(payload.getIsin()));
        security.setAssetClass(payload.getAssetClass());
        security.setAssetSubClass(payload.getAssetSubClass());
        if (requestExecutionContext.isValidateOnly()) {
            return toDTO(security, null, null);
        }

        repository.persist(security);
        securityCreated.fire(new SecurityCreated(security.getId()));
        return toDTO(security, null);
    }

    /**
     * The ISIN is checked before anything is changed, so a rejected update does not mark the
     * transaction for rollback. Within the transaction of a calling process, the process can then
     * report the rejection as validation error instead of failing to commit.
     */
    @Override
    @Transactional(dontRollbackOn = InvalidInvestmentException.class)
    public void update(final UUID id, final UpdateSecurityDTO payload)
            throws DataNotFoundException {
        final Security security = repository.findSecurity(id);
        if (payload.getIsin() != null) {
            validateIsin(payload.getIsin(), security.getId());
        }

        if (requestExecutionContext.isValidateOnly()) {
            return;
        }

        if (payload.getName() != null) {
            security.setName(payload.getName());
        }
        if (payload.getCountryCode() != null) {
            security.setCountryCode(payload.getCountryCode());
        }
        if (payload.getIsin() != null) {
            security.setIsin(emptyToNull(payload.getIsin()));
        }
        if (payload.getAssetClass() != null) {
            security.setAssetClass(payload.getAssetClass());
        }
        if (payload.getAssetSubClass() != null) {
            security.setAssetSubClass(payload.getAssetSubClass());
        }
    }

    /**
     * The trades are checked before anything is changed, so a rejected deletion does not mark
     * the transaction for rollback. Within the transaction of a calling process, the process can
     * then report the rejection as validation error instead of failing to commit.
     */
    @Override
    @Transactional(dontRollbackOn = InvalidInvestmentException.class)
    public void delete(final UUID id) throws DataNotFoundException {
        final Security security = repository.findSecurity(id);
        if (!repository.findAccountsTrading(security).isEmpty()) {
            throw new InvalidInvestmentException("The security " + security.getTicker()
                    + " has trades and cannot be deleted");
        }

        if (requestExecutionContext.isValidateOnly()) {
            return;
        }

        repository.remove(security);
    }

    /**
     * An ISIN identifies exactly one security.
     */
    private void validateIsin(final String isin, final UUID securityId) {
        if (isin == null || isin.isEmpty()) {
            return;
        }
        repository.findSecurityByIsin(isin)
                .filter(other -> !other.getId().equals(securityId))
                .ifPresent(other -> {
                    throw new InvalidInvestmentException("The ISIN " + isin
                            + " is already used by the security " + other.getTicker());
                });
    }

    private SecurityDTO toDTO(final Security security, final SecurityPrice latestPrice) {
        return toDTO(security, latestPrice, icons.availability(security.getId()));
    }

    private SecurityDTO toDTO(final Security security, final SecurityPrice latestPrice,
            final Boolean hasIcon) {
        final SecurityDTO dto = mapper.toDTO(security, latestPrice);
        dto.setHasIcon(hasIcon);
        return dto;
    }

    private static String emptyToNull(final String value) {
        return value == null || value.isEmpty() ? null : value;
    }

    @Override
    public ListDTO<SecurityDTO> read(final String search) {
        final String text = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        final List<Security> securities = repository.findAllSecurities()
                .stream()
                .filter(security -> text.isEmpty()
                        || security.getTicker().toLowerCase(Locale.ROOT).contains(text)
                        || security.getName().toLowerCase(Locale.ROOT).contains(text)
                        || security.getIsin() != null
                        && security.getIsin().toLowerCase(Locale.ROOT).contains(text))
                .toList();
        final List<UUID> ids = securities.stream().map(Security::getId).toList();
        final Map<UUID, SecurityPrice> latestPrices = repository.findLatestPrices(ids);
        final Map<UUID, Boolean> hasIcons = icons.availability(ids);
        final List<SecurityDTO> data = securities.stream()
                .map(security -> toDTO(security, latestPrices.get(security.getId()),
                        hasIcons.get(security.getId())))
                .toList();
        return new ListDTO<>(data, Long.valueOf(data.size()));
    }

    @Override
    public SecurityDTO read(final UUID id) throws DataNotFoundException {
        final Security security = repository.findSecurity(id);
        return toDTO(security, repository.findLatestPrices(List.of(id)).get(id));
    }

    /**
     * Not transactional on purpose: the icon provider may be called over the network and must not
     * hold a database transaction open.
     */
    @Override
    @Transactional(Transactional.TxType.NOT_SUPPORTED)
    public SecurityIconDTO readIcon(final UUID id) throws DataNotFoundException {
        return icons.read(id);
    }

    @Override
    public SecurityPriceDTO setPrice(final UUID securityId, final SetSecurityPriceDTO payload)
            throws DataNotFoundException {
        final Security security = repository.findSecurity(securityId);
        final SecurityPrice price = repository.findPrice(security, payload.getDate())
                .orElseGet(() -> newPrice(security, payload.getDate()));
        storePrice(price, payload.getPrice(), null, SecurityPriceDTO.MANUAL_SOURCE);
        return mapper.toDTO(price);
    }

    @Override
    public SecurityPriceDTO setProviderPrice(final UUID securityId,
            final SetProviderSecurityPriceDTO payload) throws DataNotFoundException {
        if (SecurityPriceDTO.MANUAL_SOURCE.equals(payload.getSource())) {
            throw new InvalidInvestmentException("A provider price cannot have the source "
                    + SecurityPriceDTO.MANUAL_SOURCE);
        }
        final Security security = repository.findSecurity(securityId);
        final SecurityPrice existing =
                repository.findPrice(security, payload.getDate()).orElse(null);
        final SecurityPricePolicy.Decision decision =
                SecurityPricePolicy.decide(existing, payload.getPriceTime());
        if (decision == SecurityPricePolicy.Decision.KEEP_MANUAL
                || decision == SecurityPricePolicy.Decision.KEEP_NEWER) {
            return mapper.toDTO(existing);
        }
        final SecurityPrice price = decision == SecurityPricePolicy.Decision.CREATE
                                    ? newPrice(security, payload.getDate())
                                    : existing;
        storePrice(price, payload.getPrice(), payload.getPriceTime(), payload.getSource());
        return mapper.toDTO(price);
    }

    private static SecurityPrice newPrice(final Security security, final LocalDate date) {
        final SecurityPrice price = new SecurityPrice();
        price.setSecurity(security);
        price.setDate(date);
        price.setCurrency(security.getCurrency());
        return price;
    }

    private void storePrice(final SecurityPrice price, final BigDecimal value,
            final Instant priceTime, final String source) {
        price.setPrice(value);
        price.setPriceTime(priceTime);
        price.setSource(source);
        if (price.getId() == null) {
            repository.persist(price);
        }

        // the market value of all accounts holding the security changes from the price date on
        repository.findAccountsTrading(price.getSecurity())
                .stream()
                .sorted()
                .forEach(accountId -> balanceSync.recalculate(accountId, price.getDate()));
    }

    @Override
    public ListDTO<SecurityPriceDTO> readPrices(final UUID securityId, final LocalDate startDate,
            final LocalDate endDate) throws DataNotFoundException {
        final Security security = repository.findSecurity(securityId);
        final List<SecurityPriceDTO> data = repository.findPrices(List.of(security.getId()))
                .stream()
                .filter(price -> startDate == null || !price.getDate().isBefore(startDate))
                .filter(price -> endDate == null || !price.getDate().isAfter(endDate))
                .map(mapper::toDTO)
                .toList();
        return new ListDTO<>(data, Long.valueOf(data.size()));
    }
}
