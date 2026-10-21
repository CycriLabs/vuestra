# Accounting – use cases

How to use the features of [FEATURES.md](FEATURES.md) for a typical private household in
Germany. The example covers five accounts:

| Account                         | German term              | Purpose                                                         |
|---------------------------------|--------------------------|-----------------------------------------------------------------|
| Main account                    | Girokonto                | salary in; rent, insurances, card payments, PayPal, … out       |
| Credit card                     | Kreditkarte              | card purchases, settled monthly from the main account           |
| Savings account                 | Tagesgeldkonto           | regular transfers from the main account, earns interest         |
| Two brokerage accounts          | Depot + Verrechnungskonto | manual buys/sells and automated ETF savings plans               |
| Building savings contract       | Bausparvertrag           | monthly deposits, earns interest, has fees                      |

Commands go through the orchestrator (`POST /business/command/accounting/...`), queries through
`GET /business/query/accounting/...`. Paths below are relative to these prefixes. Amounts follow
the sign convention: **negative = money leaves the account, positive = money arrives**.

There are no recurring transactions and no bank or broker sync yet (see [TODO.md](TODO.md)):
every booking is entered manually, through the receipt flow or through the JSON batch import.

---

## 1. One-time setup

### 1.1 Categories

Create the default set once with `POST categories/defaults`, then adapt it. Use at most two
levels, e.g.

- Expense: *Housing* → Rent, Electricity; *Insurance* → Liability, Household, Health;
  *Groceries*; *Mobility* → Fuel, Public transport; *Fees*; *Taxes*
- Income: *Salary*; *Interest*; *Dividends* (optional, see 4.4)

Reports and budgets roll subcategories up to the root category, so the root categories are the
lines of your budget. Reorganise later with `POST categories/{id}/move`; deleting a category
(`POST categories/delete`) moves its transactions to a replacement category.

### 1.2 Institutions

One institution per bank (`POST institutions`):

| Institution                 | Type         |
|-----------------------------|--------------|
| your bank (Giro, Tagesgeld) | `DEPOSITORY` |
| card issuer                 | `DEPOSITORY` |
| broker(s)                   | `INVESTMENT` |
| Bausparkasse                | `CONTRACTUAL` |

### 1.3 Accounts

Create the accounts with `POST accounts`. The `initialBalance` becomes the opening balance
(OPENING_ANCHOR valuation) — use the balance of the statement on the day you start tracking.

| Account          | `type`        | `subtype` (free text) | Notes                                                   |
|------------------|---------------|-----------------------|---------------------------------------------------------|
| Girokonto        | `DEPOSITORY`  | `checking`            |                                                         |
| Kreditkarte      | `CREDIT_CARD` | –                     | optional `creditCard` details (limit, annual fee, …)    |
| Tagesgeld        | `DEPOSITORY`  | `savings`             |                                                         |
| Depot A, Depot B | `INVESTMENT`  | `brokerage`           | the account's cash is the Verrechnungskonto             |
| Bausparvertrag   | `DEPOSITORY`  | `building savings`    | institution of type `CONTRACTUAL`                       |

```json
{
  "name": "Girokonto",
  "type": "DEPOSITORY",
  "subtype": "checking",
  "currency": "EUR",
  "status": "ACTIVE",
  "initialBalance": 2350.17,
  "institutionId": "…"
}
```

Why these types:

- **Credit card as its own account** only makes sense if the card is billed monthly (a real
  credit card). A *debit* credit card (Debitkarte, e.g. Visa Debit) and the EC/Girocard book
  directly on the Girokonto — no extra account.
- **PayPal** normally debits the Girokonto, so it is not an account. Model it as an account
  (`DEPOSITORY`, subtype `wallet`) only if you keep a PayPal balance.
- **Bausparvertrag as `DEPOSITORY`** keeps deposits, interest and fees as transactions, so the
  balance is calculated. If you only want to note the balance from the yearly statement, use
  `OTHER_ASSET` and record valuations instead. When the contract turns into a building loan
  (Bauspardarlehen), close the account and open a `LOAN` account for the loan.
- **Investment accounts** hold cash *and* securities: money transferred in raises the cash, buys
  convert cash into holdings.

### 1.4 Merchants and tags

Create merchants for the counterparties that recur and that you want to analyse (landlord,
insurers, supermarkets, PayPal, …) with `POST merchants`. Use tags for cross-cutting views that
categories cannot express, e.g. `vacation-2026`, `tax-relevant`, `household-appliances`.

### 1.5 Rules

Rules categorise transactions when they are created, so set them up before entering data
(`POST rules`). A rule matches on the transaction name (the booking text), merchant, account,
category or amount, and can set the category, merchant, kind, excluded flag or add a tag.

Salary:

```json
{
  "name": "Salary",
  "conditions": [
    { "type": "NAME", "operator": "CONTAINS", "value": "LOHN/GEHALT" },
    { "type": "ACCOUNT", "operator": "EQUALS", "value": "<girokonto-id>" }
  ],
  "actions": [
    { "type": "SET_CATEGORY", "value": "<salary-category-id>" }
  ]
}
```

More examples for this setup:

| Condition                                                       | Actions                                                  |
|-----------------------------------------------------------------|----------------------------------------------------------|
| name contains `Miete`                                           | category Rent, merchant landlord                         |
| name contains `Allianz` OR name contains `HUK`                  | category Insurance                                       |
| name contains `REWE` OR name contains `EDEKA`                   | category Groceries                                       |
| name contains `Zinsen` AND account = Tagesgeld                  | kind `INTEREST`, category Interest                       |
| name contains `Zinsen` AND account = Bausparvertrag             | kind `INTEREST`, category Interest                       |
| name contains `Kontoführung` OR name contains `Jahresentgelt`   | kind `FEE`, category Fees                                |
| name contains `PayPal` AND name contains `Spotify`              | category Subscriptions, merchant Spotify                 |

Multiple conditions are combined with AND; for OR use a `COMPOUND` condition with operator `OR`
and nested `conditions`. A new rule only applies to future transactions — run it on existing ones
with `POST rules/{id}/apply`, first as a dry run to see how many transactions would change.

Rules never overwrite what you changed by hand (locked attributes), and they never change the
kind of a transfer.

---

## 2. Daily bookings on the Girokonto

### 2.1 Salary, rent, insurances, direct debits

Create each booking as a `FINAL` transaction on the Girokonto
(`POST accounts/{accountId}/transactions`), positive for income, negative for expenses:

```json
{
  "status": "FINAL",
  "description": "LOHN/GEHALT 09/2026 ACME GmbH",
  "amount": 3412.50,
  "issueDate": "2026-09-30T00:00:00",
  "creator": "me"
}
```

The rules from 1.5 fill category, merchant and kind. Leave `kind` empty (= `STANDARD`) for
normal income and expenses. Use these kinds when they apply:

| Situation                                                  | Kind       | Effect                               |
|------------------------------------------------------------|------------|--------------------------------------|
| salary, rent, insurances, groceries, …                     | `STANDARD` | income / expense, in the budget      |
| tax refund, bonus, new washing machine                     | `ONE_TIME` | income / expense, **not** in budget  |
| account fee, card fee                                      | `FEE`      | expense, in the budget               |
| interest (earned or overdraft interest)                    | `INTEREST` | income or expense, in the budget     |

`ONE_TIME` keeps big irregular items out of the monthly budget and its suggestions while they
still show up in the income statement. Set `excluded: true` for bookings that should not appear
in reports or budgets at all (e.g. an expense you pay for a friend who pays you back) — they
still count in the balance.

### 2.2 EC card and debit card

Payments with the Girocard or a debit card are ordinary transactions on the Girokonto.

### 2.3 PayPal

The bank statement only shows something like `PayPal Europe … Spotify`. Either

- write rules on the booking text (as in 1.5), or
- set the category and merchant by hand; manual changes are locked against rules.

If one PayPal payment covers several things, split the transaction into **items**, each with its
own category and amount; the item amounts must add up to the transaction amount.

### 2.4 Receipts

For a supermarket receipt with mixed contents, attach a photo or PDF
(`POST accounts/{accountId}/transactions/attach-receipt`). The AI receipt service creates a
`DRAFT` transaction with one item per line. Check it, then apply it
(`apply-draft-transaction`) or discard it (`discard-draft-transaction`). Drafts do not count in
balances, reports or budgets until they are applied.

### 2.5 Bulk entry

To enter a month of bookings at once, use the JSON batch import of `batch-processing` or the bulk
endpoint of the accounting REST API (`accounts/{accountId}/transactions/bulk`). Rules run for
every created transaction.

---

## 3. Credit card

If the card is billed monthly:

1. Book every card purchase as a negative transaction on the **Kreditkarte** account. It is an
   expense with its normal category; the outstanding balance of the card grows.
2. When the bill is debited from the Girokonto, record it as a **transfer** from the Girokonto to
   the Kreditkarte (`POST transfers`):

   ```json
   {
     "fromAccountId": "<girokonto-id>",
     "toAccountId": "<kreditkarte-id>",
     "description": "Kreditkartenabrechnung 09/2026",
     "amount": 734.20,
     "issueDate": "2026-10-02T00:00:00"
   }
   ```

   The outflow on the Girokonto gets the kind `CC_PAYMENT`, so the purchases are **not counted
   twice** as expenses. The card balance goes back to zero.
3. Compare the card balance with the statement (see 7.1).

If you entered both legs separately (e.g. imported the Girokonto and the card statement), let
the system find the pairs instead: `POST transfers/match` suggests `PENDING` transfers with the
exact opposite amount and a date at most 4 days apart. Confirm them with
`POST transfers/{id}/confirm` or reject them with `POST transfers/{id}/reject`.

---

## 4. Moving money between your own accounts

Savings are not expenses. Every move of money between your own accounts is a **transfer**, which
books both legs as `FUNDS_MOVEMENT`: they change the balances but are neither income nor expense
and stay out of the budget.

### 4.1 Girokonto → Tagesgeld

```json
{
  "fromAccountId": "<girokonto-id>",
  "toAccountId": "<tagesgeld-id>",
  "description": "Umbuchung Tagesgeld",
  "amount": 500.00,
  "issueDate": "2026-10-01T00:00:00"
}
```

Withdrawals from the Tagesgeld back to the Girokonto are a transfer in the other direction.

### 4.2 Interest on the Tagesgeld

Book the interest credit as a positive transaction on the Tagesgeld with kind `INTEREST` and the
category *Interest* (or let the rule from 1.5 do it). It counts as income in the income statement
and in the budget's actual income.

German banks pay out interest net of tax (Abgeltungsteuer + Soli). Either book the net amount, or
book the gross interest and the withheld tax as two transactions (`INTEREST` and a `STANDARD`
expense in category *Taxes*) if you want to see the tax.

### 4.3 Girokonto → Bausparvertrag

The monthly deposit is a transfer from the Girokonto to the Bausparvertrag, exactly like 4.1.

On the Bausparvertrag itself:

| Booking                                    | Kind       | Category |
|--------------------------------------------|------------|----------|
| yearly interest credit                     | `INTEREST` | Interest |
| contract fee (Abschlussgebühr), one-time   | `FEE`      | Fees     |
| yearly account fee (Kontogebühr)           | `FEE`      | Fees     |

The opening fee is usually offset against the first deposits; book it as a negative `FEE`
transaction on the Bausparvertrag so the balance matches the statement. Use the yearly
statement to reconcile the account (see 7.1).

### 4.4 Girokonto → brokerage account

Before you can buy, the money has to arrive in the cash of the investment account (the
Verrechnungskonto): a transfer from the Girokonto to the Depot, like 4.1. If your broker debits
savings plans directly from the Girokonto, record the debit as such a transfer as well.

---

## 5. Investments

### 5.1 Securities

Create each security once (`POST securities`), shared by both brokerage accounts:

```json
{
  "ticker": "VWCE",
  "name": "Vanguard FTSE All-World UCITS ETF (Acc)",
  "isin": "IE00BK5BQT80",
  "exchangeOperatingMic": "XETR",
  "countryCode": "IE",
  "currency": "EUR",
  "assetClass": "EQUITY",
  "assetSubClass": "ETF"
}
```

The ISIN is validated and unique, so a security cannot be created twice. Find it later with the
search on ticker, name or ISIN. A security created by mistake can be deleted
(`POST securities/{id}/delete`) as long as it has no trades; its prices and its watchlist entry
are deleted with it.

### 5.2 Manual buys and sells

Record a trade on the investment account (`POST accounts/{accountId}/trades`):

```json
{
  "securityId": "<vwce-id>",
  "type": "BUY",
  "date": "2026-10-05",
  "qty": 10,
  "price": 128.42,
  "fee": 4.90
}
```

A `BUY` pays `qty × price + fee` from the account's cash, a `SELL` adds the proceeds minus the fee.
Selling more than you hold is rejected. Trades are neither income nor expense; a sale shows up as
realized gain in the portfolio.

### 5.3 ETF savings plans

A savings plan is a monthly transfer plus a buy with a fractional quantity:

1. Transfer of e.g. 300.00 € from the Girokonto to the Depot (4.4).
2. `BUY` trade with the quantity and price from the execution confirmation, e.g. `qty: 2.3361`,
   `price: 128.42`, `fee: 0` (or the plan fee).

Repeat this every month — there are no recurring bookings yet.

### 5.4 Dividends and distributions

For distributing ETFs and shares, record a `DIVIDEND` trade: `qty` is the number of units held,
`price` the dividend per unit, `fee` the deductions. The cash of the account receives
`qty × price − fee`; the holdings do not change. Dividends count as income in the income
statement and the budget. Put withheld taxes into `fee` if you only care about the net amount.

Accumulating ETFs pay nothing out — nothing to book (the Vorabpauschale, if debited, is a
`STANDARD` expense in *Taxes* on the account it is debited from).

### 5.5 Interest and fees on the Verrechnungskonto

Interest on the broker's cash and custody or account fees are ordinary transactions on the
investment account with kind `INTEREST` or `FEE`.

### 5.6 Prices and portfolio

Without prices, holdings are valued with the latest trade price. To see current values, set
prices from time to time (`PUT securities/{id}/prices` with date and price), e.g. at the end of
each month. With market data enabled, the prices of the watched securities are also synchronized
on working days at 22:30 (Europe/Berlin); `POST securities/prices/sync` starts a run and
`GET securities/prices/sync` shows it (see [FEATURES.md](FEATURES.md#investments)).

The portfolio of each Depot (`GET accounts/{accountId}/investments/portfolio`) shows cash,
holdings value, total value, cost basis (weighted average), unrealized and realized gain,
dividend income and per position the allocation and asset class. The trade history is at
`GET accounts/{accountId}/investments/trades`.

### 5.7 Securities in foreign currencies

A security traded in USD is valued in the EUR Depot with exchange rates (`1 EUR = rate USD`).
They are synchronized automatically: on working days at 17:00 the backend reads the ECB
reference rates of the last 7 days from Frankfurter for EUR to the currencies of all accounts and
securities.

- Load the history once, e.g. since the first trade: `POST exchange-rates/sync` with
  `{"startDate": "2026-01-01", "endDate": "2026-10-16"}`; it starts the run in the background
  and returns it as `RUNNING`. `GET exchange-rates/sync` shows the progress of the running or the
  result of the last run, with the counts of the created, updated and skipped rates.
- Synchronizing only holidays such as `2026-12-25` or only today before the ECB publishes at
  about 16:00 CET succeeds without new rates; the run fails if the server returns no rates for
  days it has published, e.g. because of a wrong server URL or unknown currencies, and if its
  latest rates are more than 3 weekdays old (configurable; stale data of a self-hosted server).
- Correct a rate by setting it in the direction of the base currency (`POST exchange-rates` with
  from EUR, to USD, date and rate); it becomes `MANUAL` and the synchronization does not overwrite
  it. A manual USD → EUR rate does not stop the synchronization of EUR → USD at that date.
- Check the rates of a period:
  `GET exchange-rates?fromCurrency=EUR&toCurrency=USD&startDate=2026-10-01&endDate=2026-10-16&$sort=date,desc`.

---

## 6. Planning and analysis

### 6.1 Monthly budget

Open the budget of a month with `GET budgets/2026-10`; it is created on first access with one
line per root expense category.

1. Look at the suggestions (`GET budgets/2026-10/suggestions`): average and median of income,
   spending and each category over the last 3, 6 and 12 months.
2. Set the expected income and the budgeted spending (`PUT budgets/2026-10`).
3. Allocate the spending to the categories (`PUT budgets/2026-10/categories/{categoryId}`).

During the month the budget shows actual spending, available to spend and actual vs. budgeted per
category. Transfers to Tagesgeld, Bausparvertrag and the Depots are **not** spending, so the
difference between expected income and budgeted spending is what you can save.

### 6.2 Income statement and savings rate

`GET reports/income-statement?startDate=2026-01-01&endDate=2026-09-30` returns income, expense,
net and the **savings rate** for the period, with totals per root category, merchant, account and
tag. Interest from Tagesgeld and Bausparvertrag and dividends show up as income; credit card
bills are not counted twice; savings transfers are not expenses.

Use a tag (e.g. `vacation-2026`) and its total in the report to see what a trip cost across all
accounts.

### 6.3 Net worth

`GET reports/net-worth?startDate=…&endDate=…&interval=MONTH` returns assets minus liabilities
over time: Girokonto + Tagesgeld + Bausparvertrag + both Depots (cash and market value) minus the
outstanding credit card balance.

### 6.4 Account history

- Balance history per account: `GET accounts/{accountId}/balances`
- Transactions across all accounts, filtered by description, date range, status or category:
  `GET transactions`
- Chart data for one account: `GET accounts/{accountId}/transactions/data`

---

## 7. Keeping it correct

### 7.1 Reconcile with the statements

Once a month (Girokonto, credit card) or once a year (Tagesgeld, Bausparvertrag), compare the
calculated balance with the bank statement:

1. Preview: `GET accounts/{accountId}/valuations/reconciliation?date=2026-09-30&balance=4120.33`
   shows the calculated balance, the actual balance and the difference.
2. If there is a difference, first look for missing or duplicate bookings. If it remains, confirm
   with `POST accounts/{accountId}/valuations/reconcile`; this stores a RECONCILIATION valuation
   that sets the balance from that day on, without a correcting transaction.

### 7.2 Late bookings

Bookings can be entered with a past date at any time; all daily balances from that date on are
recalculated.

### 7.3 Accounts that end

When you close the Tagesgeld or the Bausparvertrag is paid out, transfer the remaining money and
set the account to `CLOSED`. Closed accounts are never deleted and keep their history in reports
and net worth.

---

## 8. Monthly routine

1. Enter the bookings of the Girokonto and the credit card (manually, receipts or batch import).
2. Check uncategorised transactions and fix them; add a rule for anything that recurs.
3. Record the savings transfers (Tagesgeld, Bausparvertrag, Depots) and the savings plan buys.
4. Run `POST transfers/match` and confirm the suggested transfers.
5. Set the month-end prices of your securities.
6. Reconcile Girokonto and credit card with their statements.
7. Review the budget of the month and prepare the next one with the suggestions.
8. Look at the income statement (savings rate) and the net worth.
