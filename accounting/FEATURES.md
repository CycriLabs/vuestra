# Accounting – feature list

Finance engine of Vuestra. This list describes the current
implementation; deferred work is tracked in [TODO.md](TODO.md). How to use the features for a
typical household is described in [USE_CASES.md](USE_CASES.md).

Commands (create, update, delete, …) are exposed through CIB seven BPMN processes of the
orchestrator (`/business/command/accounting/...`), queries through the orchestrator query facades
(`/business/query/accounting/...`). Deletes are `POST {id}/delete`.

## Foundations

- **Sign convention:** negative amounts are outflows, positive amounts inflows. `MoneyDirection` is
  the single documented place for it.
- **Money:** `Money` record (amount + currency) with `plus` / `minus` / `negate`; mixing
  currencies throws `CurrencyMismatchException`. Amounts are stored as `NUMERIC(19,4)`,
  currencies as ISO 4217 codes validated by `@IsoCurrency`.
- **Entry ledger:** every booking is an `Entry` (JOINED inheritance) with account, date, time of
  day, amount, currency, name, notes, `excluded` flag, status (DRAFT / FINAL / DISCARD),
  `externalId`, `importId` and `lockedAttributes`. Subtypes: `Transaction`, `Valuation`, `Trade`.
- **Auditing:** ledger entities are audited with Hibernate Envers (validity audit strategy,
  accounting `RevisionInfo`).
- **Schema:** Flyway migrations `V1`–`V14` in `core/src/main/resources/db/migration/accounting`;
  data is migrated, never dropped.

## Institutions

- Create, update, read and list institutions with name, type (DEPOSITORY / CONTRACTUAL /
  INVESTMENT), color and icon URL.

## Accounts

- Create, update, read and list accounts with name, description, currency, institution, type and
  free-text subtype.
- **Valuable assets** (e.g. luxury items, real estate, private companies) are asset accounts
  whose value is recorded with valuations. Asset accounts can have an asset class and sub class
  (see [Investments](#investments)); existing property accounts were migrated to REAL_ESTATE.
- **Liabilities** (mortgages, personal loans, credit cards) are LOAN, CREDIT_CARD or
  OTHER_LIABILITY accounts; their outstanding amount is recorded with valuations.
- **Account types** with derived classification and balance type:

  | Type            | Classification | Balance type |
  |-----------------|----------------|--------------|
  | DEPOSITORY      | ASSET          | CASH         |
  | INVESTMENT      | ASSET          | INVESTMENT   |
  | CRYPTO          | ASSET          | INVESTMENT   |
  | PROPERTY        | ASSET          | NON_CASH     |
  | VEHICLE         | ASSET          | NON_CASH     |
  | OTHER_ASSET     | ASSET          | NON_CASH     |
  | CREDIT_CARD     | LIABILITY      | CASH         |
  | LOAN            | LIABILITY      | NON_CASH     |
  | OTHER_LIABILITY | LIABILITY      | NON_CASH     |

- **Type-specific details:**
  - credit card: available credit, minimum payment, APR, expiration date, annual fee
  - loan: rate type (FIXED / VARIABLE), interest rate, term, initial balance
  - property: year built, area and unit
  - vehicle: make, model, year, mileage and unit

  Only the details matching the account type are accepted.
- **Opening balance:** the initial balance given on creation is stored as an OPENING_ANCHOR
  valuation.
- **Status:** ACTIVE ⇄ INACTIVE → CLOSED. Closing is final; accounts are never deleted so that
  their history is preserved.
- The currency of an account cannot be changed.
- `balance` and `cashBalance` on the account are maintained by the balance engine.

## Transactions

- Create transactions on an account, single or in bulk; update, read, and list them per account
  or across all accounts. Filters: description, date range, status, category.
- **Split items:** a transaction consists of items with their own category, amount and
  description. Without items, one item is derived from the transaction; the item amounts must sum
  up to the transaction amount.
- **Status:** DRAFT → FINAL or DISCARD. Only final transactions count in balances, reports and
  budgets. Applying a draft validates its balance.
- **Kinds:**
  - `STANDARD`: income or expense, included in budgets (default)
  - `FUNDS_MOVEMENT`: money moved between own accounts, neither income nor expense
  - `CC_PAYMENT`: credit card bill payment, not counted again as expense
  - `LOAN_PAYMENT`: loan installment, the outflow counts as expense and is included in budgets
  - `ONE_TIME`: income or expense excluded from budgets
  - `FEE`: fee, e.g. a one-time opening fee or an annual account fee; expense (income if
    refunded), included in budgets
  - `INTEREST`: interest earned (income) or paid (expense), included in budgets
- **Excluded transactions** are kept in balances, but left out of reports and budgets.
- **Tags:** see [Merchants and tags](#merchants-and-tags).
- **Merchants and categories** can be assigned per transaction (categories also per item) and
  cleared again. When the category of a transaction changes, its items with the previous category
  follow; items of a split with other categories keep theirs. The orchestrator only updates
  category and merchant; amount, date and status are corrected with counter bookings.
- **Locked attributes:** manually changed category, merchant, excluded flag or kind are locked, so
  rules never overwrite them.
- **Chart data:** time series of an account's transactions with a configurable number of data
  points.

## Receipts and drafts (orchestrator)

- Attach a receipt to an account, parse it with the AI receipt service (`ai-nexus`) and create a
  DRAFT transaction with its items.
- Create a receipt transaction, apply a draft (DRAFT → FINAL) or discard it.

## Batch import (batch-processing)

- JBeret job that reads transactions from a JSON file in the import directory and creates them in
  bulk. The legacy `type` field (PAYMENT / PURCHASE / TRANSFER) is mapped to the transaction kind.

## Categories

- Create, update, read and list categories with name, color, icon and classification (INCOME /
  EXPENSE).
- **Hierarchy:** at most two levels (root category and subcategories); subcategories have the
  classification of their parent. Reports and budgets roll subcategories up to their root
  (`CategoryTree`).
- **Move:** move a category to another root category with the same classification, or make it a
  root category. A category with subcategories cannot become a subcategory. Its transactions keep
  the category; budgets drop the allocation of a former root category and add new root categories
  with zero.
- **Defaults:** create a default set of categories (only if none exist yet).
- **Delete with reassignment:** transactions of a deleted category are moved to a replacement
  category; budget allocations of the category are removed.

## Merchants and tags

- Create, update, read and list merchants (name, color, icon URL) and tags (name, color).
- **Entry tags:** add, remove and list the tags of any ledger entry (transaction, trade or
  valuation) via `entries/{entryId}/tags`. Trades and valuations can also be tagged on creation.

## Transfers

- **Create a transfer** between two accounts: an outflow leg on the source, an inflow leg on the
  destination and a CONFIRMED transfer linking them.
- **Link** two existing transactions as a transfer.
- **Validation:** both transactions are final, on different accounts, with opposite signs; in the
  same currency the amounts cancel out exactly; the dates are at most
  `vuestra.accounting.transfers.max-date-difference-days` (default 4) apart.
- **Kind resolution:** the outflow leg becomes `LOAN_PAYMENT` if the destination is a loan,
  `CC_PAYMENT` if it is another liability, otherwise `FUNDS_MOVEMENT`; the inflow leg is always
  `FUNDS_MOVEMENT`.
- **Matching:** suggests PENDING transfers for unlinked transactions with the exact opposite
  amount in the same currency and the closest date; every transaction is used at most once and
  rejected pairs are skipped.
- **Confirm** or **reject** pending transfers; rejected pairs are remembered and both legs are
  reset to `STANDARD`.
- List transfers with filters and read single transfers.

## Valuations and reconciliation

- Create, update, read, list and delete valuations: an absolute balance of an account at a date
  (e.g. the estimated value of a property or vehicle).
- Kinds: OPENING_ANCHOR (opening balance, can be updated but not deleted), CURRENT_ANCHOR,
  RECONCILIATION.
- **Reconciliation:** preview the calculated balance, the actual balance and the difference for a
  date; confirming stores a RECONCILIATION valuation instead of a correcting transaction.

## Balances

- Daily balances per account (`balances` table): start balances, cash and non-cash inflows and
  outflows, net market flows, cash and non-cash adjustments, end balances.
- Calculated by the pure `BalanceCalculator`:
  - transactions are flows; assets grow with inflows, liabilities shrink with them
  - flows of cash and investment accounts change the cash balance, of non-cash accounts the
    non-cash balance
  - valuations set the total balance at the end of their day and record the difference as
    adjustment
  - trades move value between cash and holdings; the market value of the holdings is the non-cash
    balance and its changes are recorded as market flows
- Every entry change recalculates the balances synchronously from the earliest affected date, with
  a pessimistic lock on the account; backdated entries update all later days.
- Missing balances are backfilled on startup (`BalancesInitializer`).
- Balance history of an account as data points.

## Exchange rates

- A rate means `1 fromCurrency = rate toCurrency` and is valid from its date on until the next
  rate of the pair. Its `source` is `MANUAL` or `SYNCHRONIZED` (read only).
- **Set** a rate (`SetExchangeRateDTO`: from, to, date, rate): creates it or replaces the rate of
  the same pair and date; it becomes `MANUAL`. Both currencies are required ISO 4217 codes and
  must differ, the rate must be positive. Supports `validateOnly`.
- **Read** single rates, **delete** rates and **list** them with the filters `fromCurrency`,
  `toCurrency`, `date` (exact), `startDate` / `endDate` (inclusive), `source`, paging
  (`$top`, `$skip`) and `$sort` by `fromCurrency`, `toCurrency`, `date`, `rate` or `source`
  (default: pair and date). An unknown sort field or a start date after the end date is a 400.
- Conversion uses the latest rate on or before the date, falls back to the inverse rate and
  rounds half-even; a missing rate is reported as an error.

### Synchronization

- Rates are read from the configured provider and saved as `SYNCHRONIZED` rates
  `1 base currency = rate currency`. The provider `frankfurter` reads the reference rates of the
  ECB (one rate per working day, no API key) from a Frankfurter server, the public instance or a
  self-hosted one; further providers implement `ExchangeRateProvider`. `none` disables it.
- **Scheduled** on working days at 17:00 Europe/Berlin for the last 7 days, so that failed runs
  are repeated; it needs no user and no open frontend. **Manual** runs synchronize a date range
  (default: the same window). Every run executes in the background, outside of the request and
  process transaction: starting one returns the run with the status `RUNNING` at once, and its
  progress and final counts are read from the run endpoint.
- **Conflict policy: manual rates win.** A missing rate is created; a `SYNCHRONIZED` rate is
  updated only if its value changed; a `MANUAL` rate of the same pair and date is never
  overwritten and counted as skipped. A `MANUAL` rate of the inverse pair does not block the
  synchronization, and conversions prefer the rate of the direct pair: a correction of a
  synchronized rate must be entered in the direction of the base currency (e.g. EUR → USD).
  Setting a synchronized rate makes it `MANUAL`; a deleted rate is created again by the next run.
  Repeated runs are idempotent: rates are unique per pair and date and unchanged ones are skipped.
- Every retrieved rate is validated (currencies, positive rate) and saved in a transaction of its
  own, so a failing rate does not stop the others.
- Only one run at a time; a second one is rejected and a scheduled one is skipped while another
  is running.
- The result reports status (`RUNNING`, `SUCCEEDED`, `COMPLETED_WITH_ERRORS`, `FAILED`), trigger,
  provider, currencies, range, timestamps, the numbers of retrieved, created, updated, skipped
  and failed rates and up to 20 error messages; it is logged and the running or last run can be
  read. A provider that cannot be reached or answers invalidly fails the run.
- If the range up to the latest day the provider has published rates for has a weekday (Monday
  to Friday), every currency must have rates: a run without any rate fails with a message naming
  the base currency, the currencies and the range (check the server URL and the currencies), and
  every currency without rates adds an error and completes the run with errors. A range without
  a publication day that the provider answers validly, e.g. only Saturdays and Sundays, TARGET
  holidays or today before the ECB publishes at about 16:00 CET, succeeds without new rates.
  Frankfurter answers a range after its latest published day with HTTP 404; its latest rates
  (`/latest`) then report that day. A provider that answers with no rates at all (e.g. an HTTP
  404 for a wrong server URL or unknown currencies) reports no latest day, so the whole range is
  checked and the run fails.
- The latest published day is trusted only if it is at most
  `max-publication-gap-weekdays` (default 3) weekdays before the end of the range, or today if
  that is earlier: the ECB publishes no rates on TARGET holidays (at most two weekdays in a row)
  and the rates of today only at about 16:00 CET. An older latest day means that the data of the
  provider is stale, e.g. a self-hosted server stopped importing: the run fails with a logged
  message naming the latest available date; rates up to that day are still saved.
- The last run is kept in memory, per instance and until the next start. The guard against
  concurrent runs and the schedule are per instance too: the accounting service is expected to
  run as a single instance; several instances would each run the schedule.

### API

| Purpose               | Orchestrator                                       | Accounting service           |
|-----------------------|----------------------------------------------------|------------------------------|
| List rates            | `GET /business/query/accounting/exchange-rates`    | `GET /exchange-rates`        |
| Read a rate           | `GET /business/query/accounting/exchange-rates/{id}` | `GET /exchange-rates/{id}` |
| Set a rate            | `POST /business/command/accounting/exchange-rates` | `PUT /exchange-rates`        |
| Delete a rate         | `POST /business/command/accounting/exchange-rates/{id}/delete` | `DELETE /exchange-rates/{id}` |
| Synchronize           | `POST /business/command/accounting/exchange-rates/sync` | `POST /exchange-rates/sync` |
| Running or last run   | `GET /business/query/accounting/exchange-rates/sync` | `GET /exchange-rates/sync` |

The synchronization request (`SyncExchangeRatesDTO`) has the optional `startDate` and `endDate`;
the end date must not be in the future. The orchestrator rejects invalid requests, a disabled
synchronization and a run while another one is running with 400 `VALIDATION_ERROR`; the
accounting service answers the latter two with 503. Reading the run before any run is a 404.

## Reports

- **Income statement** for a period, in a reporting currency: income, expense, net, savings rate,
  totals per root category, merchant, account and tag. Dividends count as uncategorized income
  of their account. The reporting currency defaults to
  `vuestra.accounting.reporting.currency` (default EUR).
- **Net worth** series (assets minus liabilities) per DAY, WEEK or MONTH from the daily balances.
- `FinancialClassification` is the single place that decides whether an entry is income,
  expense, transfer, valuation or trade, and whether it counts in reports and budgets.

## Budgets

- Monthly budgets addressed by `YYYY-MM`, with previous / next month and a current flag; available
  from two years back (or the first entry, if older) up to one year ahead.
- A budget is created on first access; its categories are synchronized with the root expense
  categories (missing ones are added with zero, obsolete ones removed).
- Update the budgeted spending and expected income of a month and the allocation per category.
- Derived figures (never stored): actual spending, available to spend, allocated spending,
  available to allocate, actual income, remaining expected income, and actual vs. budgeted per
  category with subcategories rolled up.
- **Suggestions:** average and median of income, spending and each category over the last 3, 6
  and 12 complete months. They are never applied automatically.

## Investments

- **Securities:** create, update, delete, search and read securities (ticker, name, ISIN,
  exchange MIC, country, currency, asset class and sub class); set and list prices per date. The
  ISIN is validated (ISO 6166 check digit) and unique; the search matches ticker, name and ISIN.
  Only a security without trades can be deleted; its prices, its watchlist entry and its stored
  key figures are deleted with it.
- **Prices:** each price records its source (`MANUAL` or the id of a market-data provider) and,
  for a provider price, the time it was quoted at; securities expose the latest price with its
  time and source. A provider price never overwrites a manual price of the same day; a newer
  provider price of the same day replaces the older one.
- **Price synchronization:** reads the quotes of the watched securities (or of given securities)
  from the configured market-data provider and stores each as the provider price of its trading
  day by the rules above; existing prices are never deleted. A quote in another currency than
  the security's is rejected. Every security records its last attempt, last success and last
  error. A failing security does not stop the run; a rate limit of the provider does. Only one
  run is active at a time; it reports trigger, status (`RUNNING`, `SUCCEEDED`,
  `PARTIALLY_FAILED`, `FAILED`), start and end, the number of selected, succeeded and failed
  securities and the failures, the end of the last run that did not fail (`lastSuccessAt`) and the failures
  (`securityId`, `ticker`, `message`). A scheduled run synchronizes the watched securities on
  working days at 22:30 Europe/Berlin (`vuestra.accounting.securities.prices.sync.cron` and
  `.time-zone`; `off` disables the schedule); it is skipped while another run is in progress and
  does nothing if market data is disabled. The orchestrator starts a run with
  `POST /business/command/accounting/securities/prices/sync` (optional
  `{ "securityIds": [...] }`, default: the watched securities; the started run, 409 while a run
  is in progress, 503 if market data is disabled) and reads the running or last run since the
  start of the application with `GET /business/query/accounting/securities/prices/sync` (404 if
  none was started yet). The accounting service answers `POST /securities/prices/sync` (202 with
  the run, 409, 503) and `GET /securities/prices/sync` (404). The key figures read with
  the quote (one provider lookup for Yahoo Finance) are stored as well; failing to store them does
  not fail the security.
- **Key figures:** `GET /securities/{id}/fundamentals` reads the key figures of a security (P/E,
  market cap, dividend yield, …) from the market-data provider. The latest snapshot per security
  is stored with the time it was retrieved and served while it is younger than
  `vuestra.accounting.market-data.fundamentals-max-age`; an older or missing snapshot is read
  live and stored. If the provider is unavailable or market data is disabled, the stored
  snapshot is served regardless of its age.
- **Watchlist:** follow securities without holding them. Each security is watched at most once;
  adding a watched security again returns its existing entry. The entries are listed ordered by
  ticker with the security and the time it was added (`createdAt`), the latest price (`price`:
  value, currency, date, time, source and `stale` if its date is more than
  `vuestra.accounting.watchlist.price-stale-after-days`, default 5, days ago), the stored key
  figures (`keyFigures`, an object of named figures that may gain further ones) and the error of
  the last price synchronization of the security (`lastSyncError`); `price` and `keyFigures` are
  `null` if unknown. The list carries `lastSuccessfulSyncAt`, the end of the last price
  synchronization run that did not fail since the start of the application, or else the latest
  synchronization of a watched security. The orchestrator lists them
  with `GET /business/query/accounting/watchlist`, adds with
  `POST /business/command/accounting/watchlist` (`{ "securityId": … }`) and removes with
  `DELETE /business/command/accounting/watchlist/{securityId}` (not `POST …/delete`); it rejects
  an unknown security or removing an unwatched one with 400 `VALIDATION_ERROR`. The accounting
  service answers `GET /watchlist`, `POST /watchlist` (201) and `DELETE /watchlist/{securityId}`
  (204; 404 if the security is not watched).
- **Asset classes:** COMMODITY, EQUITY, FIXED_INCOME, LIQUIDITY, REAL_ESTATE; **sub classes:**
  BOND, CASH, COMMODITY, CRYPTOCURRENCY, ETF, MUTUAL_FUND, PRECIOUS_METAL, PRIVATE_EQUITY, STOCK.
  Class and sub class are independent of each other.
- **Trades:** BUY / SELL / DIVIDEND entries on investment accounts with security, date, quantity,
  price, fee, notes and tags; create, list, read and delete them. Selling more than the held
  quantity is rejected.
- **Dividends:** quantity and dividend per unit of a security; the account receives the dividend
  minus the fee. Dividends do not change the holdings and count as income in reports and
  budgets.
- **Holdings:** daily quantity per security, valued with the latest price on or before the day
  (or the latest trade price).
- **Portfolio:** cash balance, holdings value, total value, cost basis, unrealized and realized
  gain, dividend income, and per position quantity, price, market value, average cost,
  unrealized gain (absolute and in percent), realized gain, dividends, allocation, ISIN and asset
  class.
- Cost basis uses the weighted average method behind a `CostBasisStrategy` interface.

## Rules

- Create, update (replace), delete, read and list rules with name, effective date and active flag.
- **Conditions** (nested AND / OR groups):
  - name contains / equals (case-insensitive)
  - merchant equals / is empty
  - account equals
  - category equals / is empty
  - absolute amount equals / greater than / less than
- **Actions:** set category, set merchant, add tag, set excluded, set kind (STANDARD, ONE_TIME,
  FEE or INTEREST; transfers keep their kind).
- Active rules run once when a transaction is created (single and bulk), each evaluating the
  transaction as it was before any rule ran; locked attributes are never changed.
- **Apply a rule to existing transactions**, optionally as a dry run that only reports how many
  transactions match and would change.
- Every change made by a rule is logged in `rule_applications`.
- Rule definitions are validated: operators fit the condition type, values can be parsed and
  referenced records exist.

## Configuration

| Property                                               | Default | Purpose                                    |
|--------------------------------------------------------|---------|--------------------------------------------|
| `vuestra.accounting.reporting.currency`                | `EUR`   | currency of reports and new budgets        |
| `vuestra.accounting.transfers.max-date-difference-days` | `4`     | maximum days between the legs of a transfer |
| `vuestra.accounting.market-data.fundamentals-max-age` | `12H` | age up to which stored key figures of a security are served without reading the provider |
| `vuestra.accounting.watchlist.price-stale-after-days` | `5` | days after which the latest price of a watched security is `stale` |
| `vuestra.accounting.exchange-rates.sync.provider`     | `frankfurter` | exchange-rate provider; `none` disables the synchronization |
| `vuestra.accounting.exchange-rates.sync.cron`         | `0 0 17 ? * MON-FRI` | schedule (Quartz cron); `off` disables only the schedule |
| `vuestra.accounting.exchange-rates.sync.time-zone`    | `Europe/Berlin` | time zone of the schedule              |
| `vuestra.accounting.exchange-rates.sync.base-currency` | reporting currency | currency of one unit of every synchronized rate |
| `vuestra.accounting.exchange-rates.sync.currencies`   | currencies of accounts and securities | currencies to synchronize |
| `vuestra.accounting.exchange-rates.sync.look-back-days` | `7`   | days before today a run covers by default  |
| `vuestra.accounting.exchange-rates.sync.max-publication-gap-weekdays` | `3` | weekdays the latest rates of the provider may be older than the end of a range (or today) before the run fails as stale |
| `vuestra.accounting.exchange-rates.sync.frankfurter.url` | `https://api.frankfurter.dev/v1` | Frankfurter server |
| `vuestra.accounting.exchange-rates.sync.frankfurter.timeout` | `15S` | timeout of a request to the server |
