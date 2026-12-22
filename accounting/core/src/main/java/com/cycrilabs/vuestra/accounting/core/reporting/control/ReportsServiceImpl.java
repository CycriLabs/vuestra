package com.cycrilabs.vuestra.accounting.core.reporting.control;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Year;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.reports.boundary.ReportsService;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendReportDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendReportFilterDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.IncomeStatementDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.NetWorthDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.NetWorthFilterDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.NetWorthPointDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.ReportFilterDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.ReportInterval;
import com.cycrilabs.vuestra.accounting.api.reports.entity.ReportTotalDTO;
import com.cycrilabs.vuestra.accounting.core.accounts.boundary.AccountsRepository;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.accounting.core.balances.entity.Balance;
import com.cycrilabs.vuestra.accounting.core.categories.boundary.CategoriesRepository;
import com.cycrilabs.vuestra.accounting.core.categories.entity.Category;
import com.cycrilabs.vuestra.accounting.core.exchangerates.boundary.ExchangeRatesRepository;
import com.cycrilabs.vuestra.accounting.core.merchants.boundary.MerchantsRepository;
import com.cycrilabs.vuestra.accounting.core.merchants.entity.Merchant;
import com.cycrilabs.vuestra.accounting.core.reporting.boundary.ReportsRepository;
import com.cycrilabs.vuestra.accounting.core.reporting.control.IncomeStatementCalculator.Result;
import com.cycrilabs.vuestra.accounting.core.reporting.control.IncomeStatementCalculator.Totals;
import com.cycrilabs.vuestra.accounting.core.reporting.control.NetWorthCalculator.AccountBalances;
import com.cycrilabs.vuestra.accounting.core.reporting.entity.Classification;
import com.cycrilabs.vuestra.accounting.core.tags.boundary.TagsRepository;
import com.cycrilabs.vuestra.accounting.core.tags.entity.Tag;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class ReportsServiceImpl implements ReportsService {
    /**
     * Largest totals first.
     */
    private static final Comparator<ReportTotalDTO> BY_AMOUNT = Comparator.comparing(
            (ReportTotalDTO total) -> total.getIncome().add(total.getExpense())).reversed();

    private final IncomeStatementBuilder incomeStatementBuilder;
    private final ReportsRepository repository;
    private final AccountsRepository accountsRepository;
    private final ExchangeRatesRepository exchangeRatesRepository;
    private final CategoriesRepository categoriesRepository;
    private final MerchantsRepository merchantsRepository;
    private final TagsRepository tagsRepository;
    private final ReportingConfig config;
    private final DividendReportBuilder dividendReportBuilder;

    @Override
    public IncomeStatementDTO incomeStatement(final ReportFilterDTO filter,
            final AccessContext context) {
        final Set<UUID> accountIds = readable(context);
        final String currency = currencyOf(filter);
        final Result result = incomeStatementBuilder.build(accountIds, filter.getStartDate(),
                filter.getEndDate(), currency, Classification::includedInReports);

        final Map<UUID, String> accounts = repository.findAccounts(accountIds)
                .stream()
                .collect(Collectors.toMap(Account::getId, Account::getName));
        final Map<UUID, String> merchants = merchantsRepository.findAll()
                .collect(Collectors.toMap(Merchant::getId, Merchant::getName));
        final Map<UUID, String> tags = tagsRepository.findAll()
                .collect(Collectors.toMap(Tag::getId, Tag::getName));

        final IncomeStatementDTO statement = new IncomeStatementDTO();
        statement.setStartDate(filter.getStartDate());
        statement.setEndDate(filter.getEndDate());
        statement.setCurrency(currency);
        statement.setIncome(result.total().income());
        statement.setExpense(result.total().expense());
        statement.setNet(result.total().net());
        statement.setSavingsRate(result.total().income().signum() > 0
                                 ? result.total().net()
                                         .divide(result.total().income(), 4, RoundingMode.HALF_EVEN)
                                 : null);
        statement.setCategories(categoryTotals(result.categories()));
        statement.setMerchants(totals(result.merchants(), merchants));
        statement.setAccounts(totals(result.accounts(), accounts));
        statement.setTags(totals(result.tags(), tags));
        return statement;
    }

    @Override
    public NetWorthDTO netWorth(final NetWorthFilterDTO filter, final AccessContext context) {
        final Set<UUID> accountIds = readable(context);
        final String currency = currencyOf(filter);
        final ReportInterval interval =
                filter.getInterval() == null ? ReportInterval.MONTH : filter.getInterval();

        final Map<UUID, TreeMap<LocalDate, BigDecimal>> balances = new LinkedHashMap<>();
        for (final Balance balance : repository.findBalances(accountIds,
                filter.getStartDate(), filter.getEndDate())) {
            balances.computeIfAbsent(balance.getAccountId(), id -> new TreeMap<>())
                    .put(balance.getDate(), balance.getBalance());
        }
        final List<AccountBalances> accounts = repository.findAccounts(accountIds)
                .stream()
                .map(account -> new AccountBalances(account.getType().classification(),
                        account.getCurrency(),
                        balances.getOrDefault(account.getId(), new TreeMap<>())))
                .toList();

        final NetWorthDTO netWorth = new NetWorthDTO();
        netWorth.setCurrency(currency);
        netWorth.setInterval(interval);
        netWorth.setPoints(NetWorthCalculator.calculate(accounts,
                        ReportDates.series(filter.getStartDate(), filter.getEndDate(), interval),
                        exchangeRatesRepository.loadConverter(), currency)
                .stream()
                .map(point -> {
                    final NetWorthPointDTO dto = new NetWorthPointDTO();
                    dto.setDate(point.date());
                    dto.setAssets(point.assets());
                    dto.setLiabilities(point.liabilities());
                    dto.setNetWorth(point.netWorth());
                    return dto;
                })
                .toList());
        return netWorth;
    }

    @Override
    public DividendReportDTO dividends(final DividendReportFilterDTO filter,
            final AccessContext context) {
        final int year = filter.getYear() == null ? Year.now().getValue() : filter.getYear();
        final String currency =
                filter.getCurrency() == null ? config.currency() : filter.getCurrency();
        return dividendReportBuilder.build(readable(context), year, currency);
    }

    private Set<UUID> readable(final AccessContext context) {
        return accountsRepository.findAccessibleIds(context, Permission.READ);
    }

    private String currencyOf(final ReportFilterDTO filter) {
        return filter.getCurrency() == null ? config.currency() : filter.getCurrency();
    }

    /**
     * Rolls subcategories up into their root category; the root total contains its own
     * transactions and the ones of all subcategories.
     */
    private List<ReportTotalDTO> categoryTotals(final Map<UUID, Totals> totals) {
        final Map<UUID, Category> categories = categoriesRepository.findAll()
                .collect(Collectors.toMap(Category::getId, Function.identity()));
        final Map<UUID, Totals> roots = new LinkedHashMap<>();
        final Map<UUID, List<ReportTotalDTO>> children = new LinkedHashMap<>();
        totals.forEach((categoryId, total) -> {
            final Category category = categoryId == null ? null : categories.get(categoryId);
            final UUID rootId = category == null || category.getParentId() == null
                                ? categoryId
                                : category.getParentId();
            roots.merge(rootId, total, Totals::plus);
            if (rootId != null && !rootId.equals(categoryId)) {
                children.computeIfAbsent(rootId, id -> new ArrayList<>())
                        .add(toDTO(categoryId, category.getName(), total, null));
            }
        });

        final List<ReportTotalDTO> result = new ArrayList<>();
        roots.forEach((rootId, total) -> {
            final Category root = rootId == null ? null : categories.get(rootId);
            final List<ReportTotalDTO> subcategories =
                    new ArrayList<>(children.getOrDefault(rootId, List.of()));
            subcategories.sort(BY_AMOUNT);
            result.add(toDTO(rootId, root == null ? null : root.getName(), total,
                    subcategories));
        });
        result.sort(BY_AMOUNT);
        return result;
    }

    private static List<ReportTotalDTO> totals(final Map<UUID, Totals> totals,
            final Map<UUID, String> names) {
        final List<ReportTotalDTO> result = new ArrayList<>();
        totals.forEach((id, total) -> result.add(toDTO(id, names.get(id), total, null)));
        result.sort(BY_AMOUNT);
        return result;
    }

    private static ReportTotalDTO toDTO(final UUID id, final String name, final Totals total,
            final List<ReportTotalDTO> children) {
        final ReportTotalDTO dto = new ReportTotalDTO();
        dto.setId(id);
        dto.setName(name);
        dto.setIncome(total.income());
        dto.setExpense(total.expense());
        dto.setChildren(children);
        return dto;
    }
}
