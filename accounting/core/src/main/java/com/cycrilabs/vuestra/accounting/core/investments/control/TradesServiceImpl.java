package com.cycrilabs.vuestra.accounting.core.investments.control;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountBalanceType;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.investments.boundary.TradesService;
import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateTradeDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.InvalidInvestmentException;
import com.cycrilabs.vuestra.accounting.api.investments.entity.PortfolioDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.PositionDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.TradeDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.TradeType;
import com.cycrilabs.vuestra.accounting.api.shared.entity.Money;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.core.accounts.boundary.AccountsRepository;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.accounting.core.balances.boundary.BalancesRepository;
import com.cycrilabs.vuestra.accounting.core.balances.control.AccountBalanceSync;
import com.cycrilabs.vuestra.accounting.core.exchangerates.boundary.ExchangeRatesRepository;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.CurrencyConverter;
import com.cycrilabs.vuestra.accounting.core.investments.boundary.InvestmentsRepository;
import com.cycrilabs.vuestra.accounting.core.investments.control.CostBasisStrategy.CostTrade;
import com.cycrilabs.vuestra.accounting.core.investments.control.CostBasisStrategy.Position;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Holding;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Trade;
import com.cycrilabs.vuestra.accounting.core.tags.control.EntryTagsServiceImpl;
import com.cycrilabs.vuestra.accounting.core.securityicons.control.SecurityIcons;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class TradesServiceImpl implements TradesService {
    private static final CostBasisStrategy COST_BASIS = new WeightedAverageCostBasis();

    private final InvestmentsRepository repository;
    private final AccountsRepository accountsRepository;
    private final ExchangeRatesRepository exchangeRatesRepository;
    private final AccountBalanceSync balanceSync;
    private final BalancesRepository balancesRepository;
    private final EntryTagsServiceImpl entryTags;
    private final RequestExecutionContext requestExecutionContext;
    private final SecurityIcons icons;
    private final TradeMapper mapper;

    /**
     * The rules are checked before anything is written, so a violated rule does not need to mark
     * the transaction for rollback. Within the transaction of a calling process, the process can
     * then report the violation as validation error instead of failing to commit.
     */
    @Override
    @Transactional(dontRollbackOn = { InvalidInvestmentException.class,
            MissingExchangeRateException.class })
    public TradeDTO create(final UUID accountId, final CreateTradeDTO payload)
            throws DataNotFoundException {
        final Account account = accountsRepository.findById(accountId);
        if (account.getType().balanceType() != AccountBalanceType.INVESTMENT) {
            throw new InvalidInvestmentException(
                    "Trades are only possible in investment and crypto accounts");
        }
        final Security security = repository.findSecurity(payload.getSecurityId());
        final BigDecimal qty = payload.getType() == TradeType.SELL
                               ? payload.getQty().negate()
                               : payload.getQty();
        if (payload.getType() != TradeType.DIVIDEND) {
            final List<Trade> trades = repository.findFinalTrades(accountId);
            validatePositions(trades, security.getId(), payload.getDate(), qty);
        }

        final CurrencyConverter converter = exchangeRatesRepository.loadConverter();
        final BigDecimal value = converter.convert(qty.multiply(payload.getPrice()),
                security.getCurrency(), account.getCurrency(), payload.getDate());
        final BigDecimal fee = payload.getFee() == null ? BigDecimal.ZERO : payload.getFee();

        final Trade trade = mapper.fromDTO(payload);
        trade.setAccount(account);
        trade.setSecurity(security);
        trade.setQty(qty);
        trade.setValue(value.setScale(Money.SCALE, RoundingMode.HALF_EVEN));
        trade.setFee(fee);
        // the cash of the account pays for buys and receives the proceeds of sells and the
        // dividends
        trade.setAmount(trade.isDividend()
                        ? trade.getValue().subtract(fee)
                        : trade.getValue().negate().subtract(fee));
        trade.setCurrency(account.getCurrency());
        trade.setName(name(payload.getType(), payload.getQty(), security));
        trade.setStatus(TransactionStatus.FINAL);
        if (requestExecutionContext.isValidateOnly()) {
            return mapper.toDTO(trade, accountId, null);
        }

        repository.persist(trade);
        entryTags.addAll(trade, payload.getTagIds());

        balanceSync.recalculate(accountId, trade.getDate());
        return mapper.toDTO(trade, accountId, icons.availability(security.getId()));
    }

    private static String name(final TradeType type, final BigDecimal qty,
            final Security security) {
        final String quantity = qty.stripTrailingZeros().toPlainString();
        return switch (type) {
            case BUY -> "Buy " + quantity + " " + security.getTicker();
            case SELL -> "Sell " + quantity + " " + security.getTicker();
            case DIVIDEND -> "Dividend " + security.getTicker();
        };
    }

    /**
     * Validates that no position becomes negative, i.e. that only held quantities are sold.
     */
    private static void validatePositions(final List<Trade> trades, final UUID securityId,
            final LocalDate date, final BigDecimal additionalQty) {
        final List<CostTrade> timeline = new ArrayList<>();
        for (final Trade trade : trades) {
            if (trade.getSecurity().getId().equals(securityId) && !trade.isDividend()) {
                timeline.add(new CostTrade(trade.getDate(), trade.getQty(), BigDecimal.ZERO,
                        BigDecimal.ZERO));
            }
        }
        if (additionalQty != null) {
            // a new trade counts after the existing trades of the same day
            int index = 0;
            while (index < timeline.size() && !timeline.get(index).date().isAfter(date)) {
                index++;
            }
            timeline.add(index, new CostTrade(date, additionalQty, BigDecimal.ZERO,
                    BigDecimal.ZERO));
        }
        BigDecimal qty = BigDecimal.ZERO;
        for (final CostTrade trade : timeline) {
            qty = qty.add(trade.qty());
            if (qty.signum() < 0) {
                throw new InvalidInvestmentException(
                        "The quantity of the security held on " + trade.date()
                                + " is not sufficient for this sale");
            }
        }
    }

    @Override
    public ListDTO<TradeDTO> read(final UUID accountId) throws DataNotFoundException {
        final Account account = accountsRepository.findById(accountId);
        final List<Trade> trades = repository.findFinalTrades(account.getId());
        final Map<UUID, Boolean> hasIcons = icons.availability(trades.stream()
                .map(trade -> trade.getSecurity().getId())
                .toList());
        final List<TradeDTO> data = trades.stream()
                .map(trade -> mapper.toDTO(trade, account.getId(),
                        hasIcons.get(trade.getSecurity().getId())))
                .toList();
        return new ListDTO<>(data, Long.valueOf(data.size()));
    }

    @Override
    public TradeDTO readOne(final UUID id) throws DataNotFoundException {
        final Trade trade = repository.findTrade(id);
        return mapper.toDTO(trade, trade.getAccountId(),
                icons.availability(trade.getSecurity().getId()));
    }

    @Override
    public void delete(final UUID id) throws DataNotFoundException {
        final Trade trade = repository.findTrade(id);
        final UUID accountId = trade.getAccountId();
        if (!trade.isDividend()) {
            final List<Trade> remaining =
                    new ArrayList<>(repository.findFinalTrades(accountId));
            remaining.removeIf(other -> other.getId().equals(id));
            validatePositions(remaining, trade.getSecurity().getId(), trade.getDate(), null);
        }

        entryTags.removeAll(trade);
        repository.remove(trade);
        balanceSync.recalculate(accountId, trade.getDate());
    }

    @Override
    public PortfolioDTO portfolio(final UUID accountId) throws DataNotFoundException {
        final Account account = accountsRepository.findById(accountId);
        final LocalDate today = LocalDate.now();
        final CurrencyConverter converter = exchangeRatesRepository.loadConverter();

        final Map<UUID, List<CostTrade>> tradesBySecurity = new LinkedHashMap<>();
        final Map<UUID, Security> securities = new LinkedHashMap<>();
        final Map<UUID, BigDecimal> dividends = new LinkedHashMap<>();
        for (final Trade trade : repository.findFinalTrades(accountId)) {
            securities.put(trade.getSecurity().getId(), trade.getSecurity());
            if (trade.isDividend()) {
                dividends.merge(trade.getSecurity().getId(), trade.getAmount(), BigDecimal::add);
                continue;
            }
            tradesBySecurity.computeIfAbsent(trade.getSecurity().getId(), id -> new ArrayList<>())
                    .add(new CostTrade(trade.getDate(), trade.getQty(), trade.getValue().abs(),
                            trade.getFee()));
        }
        final Map<UUID, Holding> holdings = new LinkedHashMap<>();
        repository.findLatestHoldings(accountId, today)
                .forEach(holding -> holdings.put(holding.getSecurityId(), holding));

        final Map<UUID, Boolean> hasIcons = icons.availability(securities.keySet());
        final List<PositionDTO> positions = new ArrayList<>();
        BigDecimal holdingsValue = BigDecimal.ZERO;
        BigDecimal costBasis = BigDecimal.ZERO;
        BigDecimal realizedGain = BigDecimal.ZERO;
        for (final Map.Entry<UUID, List<CostTrade>> entry : tradesBySecurity.entrySet()) {
            final Position position = COST_BASIS.calculate(entry.getValue());
            realizedGain = realizedGain.add(position.realizedGain());
            final Holding holding = holdings.get(entry.getKey());
            if (position.qty().signum() == 0 || holding == null) {
                continue;
            }
            final Security security = securities.get(entry.getKey());
            final BigDecimal marketValue = converter.convert(holding.getAmount(),
                    holding.getCurrency(), account.getCurrency(), today);
            holdingsValue = holdingsValue.add(marketValue);
            costBasis = costBasis.add(position.costBasis());
            positions.add(toPosition(security, holding, position, marketValue,
                    dividends.getOrDefault(security.getId(), BigDecimal.ZERO),
                    hasIcons.get(security.getId())));
        }
        for (final PositionDTO position : positions) {
            position.setAllocation(holdingsValue.signum() == 0
                                   ? null
                                   : position.getMarketValue()
                                           .divide(holdingsValue, 4, RoundingMode.HALF_EVEN));
        }

        final BigDecimal cashBalance = balancesRepository.findCurrent(accountId).cashBalance();
        final PortfolioDTO portfolio = new PortfolioDTO();
        portfolio.setAccountId(accountId);
        portfolio.setDate(today);
        portfolio.setCurrency(account.getCurrency());
        portfolio.setCashBalance(cashBalance);
        portfolio.setHoldingsValue(holdingsValue);
        portfolio.setTotalValue(cashBalance.add(holdingsValue));
        portfolio.setCostBasis(costBasis);
        portfolio.setUnrealizedGain(holdingsValue.subtract(costBasis));
        portfolio.setRealizedGain(realizedGain);
        portfolio.setDividendIncome(dividends.values()
                .stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        portfolio.setPositions(positions);
        return portfolio;
    }

    private PositionDTO toPosition(final Security security, final Holding holding,
            final Position position, final BigDecimal marketValue, final BigDecimal dividends,
            final Boolean hasIcon) {
        final PositionDTO dto = mapper.toPosition(security, hasIcon);
        dto.setQty(position.qty());
        dto.setPrice(holding.getPrice());
        dto.setPriceCurrency(holding.getCurrency());
        dto.setMarketValue(marketValue);
        dto.setCostBasis(position.costBasis());
        dto.setAverageCost(position.costBasis()
                .divide(position.qty(), Money.SCALE, RoundingMode.HALF_EVEN));
        dto.setUnrealizedGain(marketValue.subtract(position.costBasis()));
        dto.setUnrealizedGainPercent(position.costBasis().signum() == 0
                                     ? null
                                     : dto.getUnrealizedGain().divide(position.costBasis(), 4,
                                             RoundingMode.HALF_EVEN));
        dto.setRealizedGain(position.realizedGain());
        dto.setDividends(dividends);
        return dto;
    }
}
