package com.cycrilabs.vuestra.accounting.api.accounts.entity;

/**
 * Specifies all available account types. The type determines the {@link AccountClassification}
 * and the {@link AccountBalanceType} of an account and cannot be changed after creation.
 */
public enum AccountType {
    /**
     * Checking, savings or other cash deposit accounts.
     */
    DEPOSITORY(AccountClassification.ASSET, AccountBalanceType.CASH),
    /**
     * Brokerage or retirement accounts holding securities and cash.
     */
    INVESTMENT(AccountClassification.ASSET, AccountBalanceType.INVESTMENT),
    /**
     * Crypto currency wallets or exchange accounts.
     */
    CRYPTO(AccountClassification.ASSET, AccountBalanceType.INVESTMENT),
    /**
     * Real estate; the balance is the estimated value.
     */
    PROPERTY(AccountClassification.ASSET, AccountBalanceType.NON_CASH),
    /**
     * Cars, motorcycles etc.; the balance is the estimated value.
     */
    VEHICLE(AccountClassification.ASSET, AccountBalanceType.NON_CASH),
    /**
     * Any other asset that does not fit into one of the other types.
     */
    OTHER_ASSET(AccountClassification.ASSET, AccountBalanceType.NON_CASH),
    /**
     * Credit cards; the balance is the amount owed.
     */
    CREDIT_CARD(AccountClassification.LIABILITY, AccountBalanceType.CASH),
    /**
     * Mortgages, student loans etc.; the balance is the amount owed.
     */
    LOAN(AccountClassification.LIABILITY, AccountBalanceType.NON_CASH),
    /**
     * Any other liability that does not fit into one of the other types.
     */
    OTHER_LIABILITY(AccountClassification.LIABILITY, AccountBalanceType.NON_CASH);

    private final AccountClassification classification;
    private final AccountBalanceType balanceType;

    AccountType(final AccountClassification classification,
            final AccountBalanceType balanceType) {
        this.classification = classification;
        this.balanceType = balanceType;
    }

    public AccountClassification classification() {
        return classification;
    }

    public AccountBalanceType balanceType() {
        return balanceType;
    }

    public boolean isAsset() {
        return classification == AccountClassification.ASSET;
    }

    public boolean isLiability() {
        return classification == AccountClassification.LIABILITY;
    }
}
