# Accounting – open work

The finance engine was built in phases (Phase 0–10: money, account types, entry ledger,
transaction kinds, category hierarchy, transfers, balances, reporting, budgets, investments,
rules). The following phases and decisions are deferred.

## Phase 11: CSV import (`V13__imports.sql`)

- Entities:
    - `Import`: type TRANSACTION / TRADE / ACCOUNT, status, column mappings, date format, number
      format, signage convention, amount strategy, raw and normalized CSV.
    - `ImportRow`: one normalized row with its validation errors.
    - `ImportMapping`: CSV value → Category / Account / Merchant / Tag, with `create_when_empty`.
- Pipeline: upload → normalize → map columns → map values → validate → **dry-run preview** →
  commit.
    - Commit creates entries with `entries.import_id` set (column already exists since V4).
    - Duplicates are detected by `entries.external_id` (already exists) or by
      (account, date, amount, name).
    - After commit, `RuleEngine` and `TransferMatcher` run on the new entries, and
      `AccountBalanceSync.recalculate` runs once per account from the earliest imported date.
    - Revert deletes all entries with that `import_id` and recalculates the balances.
- Raw files can be stored through the `attachments` module, large commits can run through
  `batch-processing` (JBeret, see `TransactionsItemWriter`).
- Bulk-update operation for entries (category, merchant, tags, date, notes, excluded). Manual
  changes must be added to `entries.locked_attributes` like single updates do.
- Orchestrator: BPMN processes for create/commit/revert import and bulk update, query endpoints
  for the preview.

## Phase 12: Provider sync (outline only)

- `ProviderConnection`, `ProviderAccount` and `Sync` (state machine pending → syncing →
  completed / failed, with parent/child syncs).
- Provider DTOs are normalized to entries. Pipeline: deduplicate on `external_id`, respect
  `locked_attributes`, run the rules, run the transfer matcher, recalculate balances.
- Exchange-rate and security-price providers plug in behind the same abstraction (today rates and
  prices are entered manually).
- `DataEnrichment` table for provider metadata.

## Open questions

- Should transactions created by the batch import default to status FINAL instead of DRAFT?
- Should `TransactionDTO` expose the `transferId` of a linked transfer?
- Should allocating more than the budgeted spending to budget categories be a hard error instead
  of a negative `availableToAllocate`?
- Is an explicit "move category" operation (re-parenting with its transactions) needed?
- ACLs: there is deliberately no household or `household_id`. Access control is still to be
  designed; `creator` is kept on the entities until then.
