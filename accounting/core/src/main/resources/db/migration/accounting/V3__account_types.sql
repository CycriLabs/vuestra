-- Account types: every account has an immutable type that determines its classification
-- (asset/liability) and balance type (cash/non-cash/investment), see AccountType.
-- Type-specific attributes live in details tables that share the primary key with the account.

-- com.cycrilabs.vuestra.accounting.core.accounts.entity.Account
-- Existing accounts were all bank accounts, so they become DEPOSITORY accounts.
ALTER TABLE accounts
    ADD COLUMN type    VARCHAR(255),
    ADD COLUMN subtype VARCHAR(255);
UPDATE accounts
SET type = 'DEPOSITORY';
ALTER TABLE accounts
    ALTER COLUMN type SET NOT NULL;

-- com.cycrilabs.vuestra.accounting.core.accounts.entity.CreditCardDetails
CREATE TABLE credit_card_details
(
    account_id       UUID NOT NULL,
    available_credit NUMERIC(19, 4),
    minimum_payment  NUMERIC(19, 4),
    apr              NUMERIC(10, 4),
    expiration_date  DATE,
    annual_fee       NUMERIC(19, 4),

    CONSTRAINT pk_credit_card_details PRIMARY KEY (account_id),
    CONSTRAINT fk_credit_card_details_account FOREIGN KEY (account_id) REFERENCES accounts (id)
);

-- com.cycrilabs.vuestra.accounting.core.accounts.entity.LoanDetails
CREATE TABLE loan_details
(
    account_id      UUID NOT NULL,
    rate_type       VARCHAR(255),
    interest_rate   NUMERIC(10, 4),
    term_months     INTEGER,
    initial_balance NUMERIC(19, 4),

    CONSTRAINT pk_loan_details PRIMARY KEY (account_id),
    CONSTRAINT fk_loan_details_account FOREIGN KEY (account_id) REFERENCES accounts (id)
);

-- com.cycrilabs.vuestra.accounting.core.accounts.entity.PropertyDetails
CREATE TABLE property_details
(
    account_id UUID NOT NULL,
    year_built INTEGER,
    area_value NUMERIC(19, 4),
    area_unit  VARCHAR(255),

    CONSTRAINT pk_property_details PRIMARY KEY (account_id),
    CONSTRAINT fk_property_details_account FOREIGN KEY (account_id) REFERENCES accounts (id)
);

-- com.cycrilabs.vuestra.accounting.core.accounts.entity.VehicleDetails
CREATE TABLE vehicle_details
(
    account_id    UUID NOT NULL,
    make          VARCHAR(255),
    model         VARCHAR(255),
    year          INTEGER,
    mileage_value INTEGER,
    mileage_unit  VARCHAR(255),

    CONSTRAINT pk_vehicle_details PRIMARY KEY (account_id),
    CONSTRAINT fk_vehicle_details_account FOREIGN KEY (account_id) REFERENCES accounts (id)
);

CREATE INDEX idx_accounts_type
    ON accounts (type);
