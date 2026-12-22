package com.cycrilabs.vuestra.accounting.core.budgets.control;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.budgets.boundary.BudgetsService;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetSubcategoryDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetSuggestionDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetSuggestionsDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.InvalidBudgetException;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.UpdateBudgetCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.UpdateBudgetDTO;
import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryClassification;
import com.cycrilabs.vuestra.accounting.core.accounts.boundary.AccountsRepository;
import com.cycrilabs.vuestra.accounting.core.budgets.boundary.BudgetsRepository;
import com.cycrilabs.vuestra.accounting.core.budgets.control.BudgetCalculator.Actuals;
import com.cycrilabs.vuestra.accounting.core.budgets.control.BudgetCalculator.CategoryResult;
import com.cycrilabs.vuestra.accounting.core.budgets.control.BudgetCalculator.Plan;
import com.cycrilabs.vuestra.accounting.core.budgets.control.BudgetCalculator.Result;
import com.cycrilabs.vuestra.accounting.core.budgets.control.BudgetStatistics.Stats;
import com.cycrilabs.vuestra.accounting.core.budgets.entity.Budget;
import com.cycrilabs.vuestra.accounting.core.budgets.entity.BudgetCategory;
import com.cycrilabs.vuestra.accounting.core.categories.boundary.CategoriesRepository;
import com.cycrilabs.vuestra.accounting.core.categories.entity.Category;
import com.cycrilabs.vuestra.accounting.core.reporting.control.IncomeStatementBuilder;
import com.cycrilabs.vuestra.accounting.core.reporting.control.IncomeStatementCalculator;
import com.cycrilabs.vuestra.accounting.core.reporting.control.ReportingConfig;
import com.cycrilabs.vuestra.accounting.core.reporting.entity.Classification;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class BudgetsServiceImpl implements BudgetsService {
    private static final int SUGGESTION_MONTHS = 12;

    private final BudgetsRepository repository;
    private final AccountsRepository accountsRepository;
    private final CategoriesRepository categoriesRepository;
    private final IncomeStatementBuilder incomeStatementBuilder;
    private final ReportingConfig reportingConfig;

    @Override
    public BudgetDTO read(final String month, final AccessContext context) {
        final BudgetMonth budgetMonth = validMonth(month);
        final Budget budget = repository.findByPeriod(budgetMonth.startDate(),
                budgetMonth.endDate()).orElse(null);
        return toDTO(budgetMonth, budget, readable(context));
    }

    @Override
    public BudgetDTO update(final String month, final UpdateBudgetDTO payload,
            final AccessContext context) {
        final BudgetMonth budgetMonth = validMonth(month);
        final Budget budget = findOrBootstrap(budgetMonth);
        if (payload.getBudgetedSpending() != null) {
            budget.setBudgetedSpending(payload.getBudgetedSpending());
        }
        if (payload.getExpectedIncome() != null) {
            budget.setExpectedIncome(payload.getExpectedIncome());
        }
        return toDTO(budgetMonth, budget, readable(context));
    }

    @Override
    public BudgetDTO updateCategory(final String month, final UUID categoryId,
            final UpdateBudgetCategoryDTO payload, final AccessContext context) {
        final BudgetMonth budgetMonth = validMonth(month);
        final Budget budget = findOrBootstrap(budgetMonth);
        final BudgetCategory budgetCategory = budget.getCategories()
                .stream()
                .filter(category -> category.getCategory().getId().equals(categoryId))
                .findFirst()
                .orElseThrow(() -> new InvalidBudgetException(
                        "Budgets can only be allocated to root expense categories"));
        budgetCategory.setBudgetedSpending(payload.getBudgetedSpending());
        return toDTO(budgetMonth, budget, readable(context));
    }

    @Override
    public BudgetSuggestionsDTO suggest(final String month, final AccessContext context) {
        final BudgetMonth budgetMonth = validMonth(month);
        final Set<UUID> accountIds = readable(context);
        final String currency = repository.findByPeriod(budgetMonth.startDate(),
                        budgetMonth.endDate())
                .map(Budget::getCurrency)
                .orElse(reportingConfig.currency());
        final List<Category> roots = rootExpenseCategories();
        final Map<UUID, UUID> parents = parents();
        final YearMonth earliest = repository.findEarliestEntryDate(accountIds)
                .map(YearMonth::from)
                .orElse(budgetMonth.month());

        // complete months before the budget month, most recent first
        final List<BigDecimal> income = new ArrayList<>();
        final List<BigDecimal> spending = new ArrayList<>();
        final Map<UUID, List<BigDecimal>> categories = new LinkedHashMap<>();
        roots.forEach(root -> categories.put(root.getId(), new ArrayList<>()));
        for (int i = 1; i <= SUGGESTION_MONTHS; i++) {
            final YearMonth past = budgetMonth.month().minusMonths(i);
            if (past.isBefore(earliest)) {
                break;
            }
            final Actuals actuals = actuals(accountIds, past.atDay(1),
                    past.atEndOfMonth(), currency);
            income.add(actuals.income());
            spending.add(actuals.spending());
            final Map<UUID, BigDecimal> byRoot = new HashMap<>();
            actuals.spendingByCategory().forEach((categoryId, amount) -> {
                if (categoryId != null) {
                    byRoot.merge(parents.getOrDefault(categoryId, categoryId), amount,
                            BigDecimal::add);
                }
            });
            categories.forEach((rootId, amounts) ->
                    amounts.add(byRoot.getOrDefault(rootId, BigDecimal.ZERO)));
        }

        final Map<UUID, Category> rootsById =
                roots.stream().collect(Collectors.toMap(Category::getId, Function.identity()));
        final BudgetSuggestionsDTO suggestions = new BudgetSuggestionsDTO();
        suggestions.setMonth(budgetMonth.toString());
        suggestions.setCurrency(currency);
        suggestions.setIncome(suggestion(null, null, income));
        suggestions.setSpending(suggestion(null, null, spending));
        suggestions.setCategories(categories.entrySet()
                .stream()
                .map(entry -> suggestion(entry.getKey(),
                        rootsById.get(entry.getKey()).getName(), entry.getValue()))
                .toList());
        return suggestions;
    }

    private static BudgetSuggestionDTO suggestion(final UUID categoryId, final String name,
            final List<BigDecimal> recentFirst) {
        final BudgetSuggestionDTO suggestion = new BudgetSuggestionDTO();
        suggestion.setCategoryId(categoryId);
        suggestion.setName(name);
        suggestion.setMonths(recentFirst.size());
        final Stats three = BudgetStatistics.of(recentFirst, 3);
        final Stats six = BudgetStatistics.of(recentFirst, 6);
        final Stats twelve = BudgetStatistics.of(recentFirst, 12);
        suggestion.setAverage3Months(three.average());
        suggestion.setMedian3Months(three.median());
        suggestion.setAverage6Months(six.average());
        suggestion.setMedian6Months(six.median());
        suggestion.setAverage12Months(twelve.average());
        suggestion.setMedian12Months(twelve.median());
        return suggestion;
    }

    private Set<UUID> readable(final AccessContext context) {
        return accountsRepository.findAccessibleIds(context, Permission.READ);
    }

    private BudgetMonth validMonth(final String month) {
        return BudgetMonth.parse(month)
                .validate(repository.findEarliestEntryDate().orElse(null), LocalDate.now());
    }

    /**
     * Returns the stored budget of the month or creates it, and synchronizes its categories with
     * the current root expense categories: missing categories are added with zero, categories
     * that are no longer root expense categories are removed.
     */
    private Budget findOrBootstrap(final BudgetMonth month) {
        final Budget budget = repository.findByPeriod(month.startDate(), month.endDate())
                .orElseGet(() -> {
                    final Budget created = new Budget();
                    created.setStartDate(month.startDate());
                    created.setEndDate(month.endDate());
                    created.setCurrency(reportingConfig.currency());
                    repository.persist(created);
                    return created;
                });

        final List<Category> roots = rootExpenseCategories();
        final Set<UUID> rootIds = roots.stream().map(Category::getId).collect(Collectors.toSet());
        budget.getCategories()
                .removeIf(category -> !rootIds.contains(category.getCategory().getId()));
        final Set<UUID> existing = budget.getCategories()
                .stream()
                .map(category -> category.getCategory().getId())
                .collect(Collectors.toSet());
        for (final Category root : roots) {
            if (!existing.contains(root.getId())) {
                final BudgetCategory category = new BudgetCategory();
                category.setBudget(budget);
                category.setCategory(root);
                category.setCreator(budget.getCreator());
                budget.getCategories().add(category);
            }
        }
        return budget;
    }

    private List<Category> rootExpenseCategories() {
        return categoriesRepository.findAll()
                .filter(Category::isRoot)
                .filter(category -> category.getClassification() == CategoryClassification.EXPENSE)
                .sorted(Comparator.comparing(Category::getName))
                .toList();
    }

    private Map<UUID, UUID> parents() {
        return categoriesRepository.findAll()
                .filter(category -> category.getParentId() != null)
                .collect(Collectors.toMap(Category::getId, Category::getParentId));
    }

    private Actuals actuals(final Set<UUID> accountIds, final LocalDate start,
            final LocalDate end, final String currency) {
        final IncomeStatementCalculator.Result result = incomeStatementBuilder.build(accountIds,
                start, end, currency, Classification::includedInBudget);
        final Map<UUID, BigDecimal> spending = new HashMap<>();
        result.categories().forEach((categoryId, totals) -> {
            if (totals.expense().signum() != 0) {
                spending.put(categoryId, totals.expense());
            }
        });
        return new Actuals(result.total().income(), result.total().expense(), spending);
    }

    private BudgetDTO toDTO(final BudgetMonth month, final Budget budget,
            final Set<UUID> accountIds) {
        final String currency = budget == null ? reportingConfig.currency() : budget.getCurrency();
        final List<Category> roots = rootExpenseCategories();
        final Map<UUID, Category> categories = categoriesRepository.findAll()
                .collect(Collectors.toMap(Category::getId, Function.identity()));
        final Map<UUID, BigDecimal> allocations = new HashMap<>();
        if (budget != null) {
            budget.getCategories().forEach(category -> allocations.put(
                    category.getCategory().getId(), category.getBudgetedSpending()));
        }

        final Result result = BudgetCalculator.calculate(
                new Plan(budget == null ? null : budget.getBudgetedSpending(),
                        budget == null ? null : budget.getExpectedIncome(), allocations),
                roots.stream().map(Category::getId).toList(),
                parents(),
                actuals(accountIds, month.startDate(), month.endDate(), currency));

        final BudgetDTO dto = new BudgetDTO();
        dto.setId(budget == null ? null : budget.getId());
        dto.setMonth(month.toString());
        dto.setPreviousMonth(month.month().minusMonths(1).toString());
        dto.setNextMonth(month.month().plusMonths(1).toString());
        dto.setCurrent(month.month().equals(YearMonth.now()));
        dto.setStartDate(month.startDate());
        dto.setEndDate(month.endDate());
        dto.setCurrency(currency);
        dto.setBudgetedSpending(result.budgetedSpending());
        dto.setActualSpending(result.actualSpending());
        dto.setAvailableToSpend(result.availableToSpend());
        dto.setAllocatedSpending(result.allocatedSpending());
        dto.setAvailableToAllocate(result.availableToAllocate());
        dto.setExpectedIncome(result.expectedIncome());
        dto.setActualIncome(result.actualIncome());
        dto.setRemainingExpectedIncome(result.remainingExpectedIncome());
        dto.setCategories(result.categories()
                .stream()
                .map(category -> toDTO(category, categories))
                .toList());
        return dto;
    }

    private static BudgetCategoryDTO toDTO(final CategoryResult result,
            final Map<UUID, Category> categories) {
        final Category category = categories.get(result.categoryId());
        final BudgetCategoryDTO dto = new BudgetCategoryDTO();
        dto.setCategoryId(result.categoryId());
        dto.setName(category.getName());
        dto.setColor(category.getColor());
        dto.setBudgetedSpending(result.budgetedSpending());
        dto.setActualSpending(result.actualSpending());
        dto.setAvailableToSpend(result.availableToSpend());
        dto.setSubcategories(result.subcategorySpending()
                .entrySet()
                .stream()
                .map(entry -> {
                    final BudgetSubcategoryDTO subcategory = new BudgetSubcategoryDTO();
                    subcategory.setCategoryId(entry.getKey());
                    subcategory.setName(categories.get(entry.getKey()).getName());
                    subcategory.setActualSpending(entry.getValue());
                    return subcategory;
                })
                .toList());
        return dto;
    }
}
