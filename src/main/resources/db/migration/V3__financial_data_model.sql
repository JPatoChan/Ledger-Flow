-- Accounts table
CREATE TABLE account (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_number VARCHAR(20) NOT NULL UNIQUE,
    account_name VARCHAR(255) NOT NULL,
    currency_code VARCHAR(3) NOT NULL,
    balance NUMERIC(19, 2) NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_account_number ON account(account_number);

-- Internal transaction (from GL/ERP system)
CREATE TABLE internal_transaction (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_id UUID NOT NULL REFERENCES account(id),
    business_ref VARCHAR(50),
    transaction_type VARCHAR(50) NOT NULL,
    amount NUMERIC(19, 2) NOT NULL,
    currency_code VARCHAR(3) NOT NULL,
    posting_date DATE NOT NULL,
    posting_timestamp TIMESTAMP NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT valid_amount CHECK (amount != 0)
);

CREATE INDEX idx_internal_account ON internal_transaction(account_id);
CREATE INDEX idx_internal_ref ON internal_transaction(business_ref);
CREATE INDEX idx_internal_date ON internal_transaction(posting_date);
CREATE UNIQUE INDEX idx_internal_uniqueness ON internal_transaction(account_id, business_ref, posting_timestamp, amount)
    WHERE business_ref IS NOT NULL;

-- External transaction (from bank statement)
CREATE TABLE external_transaction (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_id UUID NOT NULL REFERENCES account(id),
    statement_ref VARCHAR(50),
    transaction_type VARCHAR(50) NOT NULL,
    amount NUMERIC(19, 2) NOT NULL,
    currency_code VARCHAR(3) NOT NULL,
    posting_date DATE NOT NULL,
    posting_timestamp TIMESTAMP NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT valid_amount CHECK (amount != 0)
);

CREATE INDEX idx_external_account ON external_transaction(account_id);
CREATE INDEX idx_external_ref ON external_transaction(statement_ref);
CREATE INDEX idx_external_date ON external_transaction(posting_date);
CREATE UNIQUE INDEX idx_external_uniqueness ON external_transaction(account_id, statement_ref, posting_timestamp, amount)
    WHERE statement_ref IS NOT NULL;

-- Reconciliation result
CREATE TABLE reconciliation_result (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    internal_id UUID NOT NULL REFERENCES internal_transaction(id),
    external_id UUID REFERENCES external_transaction(id),
    reconciliation_status VARCHAR(50) NOT NULL,
    discrepancy_amount NUMERIC(19, 2),
    discrepancy_reason VARCHAR(255),
    reconciled_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_recon_internal ON reconciliation_result(internal_id);
CREATE INDEX idx_recon_external ON reconciliation_result(external_id);
CREATE INDEX idx_recon_status ON reconciliation_result(reconciliation_status);

-- Rejected transaction
CREATE TABLE rejected_transaction (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source_type VARCHAR(50) NOT NULL,
    record_data TEXT NOT NULL,
    rejection_reason VARCHAR(500) NOT NULL,
    batch_id UUID,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_rejected_source ON rejected_transaction(source_type);
CREATE INDEX idx_rejected_batch ON rejected_transaction(batch_id);
