-- V4__reconciliation_and_anomaly_schema.sql

-- Drop the reconciliation_result table if needed to recreate with new schema
DROP TABLE IF EXISTS reconciliation_result CASCADE;

CREATE TABLE reconciliation_result (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_id UUID NOT NULL,
    internal_transaction_id UUID,
    external_transaction_id UUID,
    status VARCHAR(50) NOT NULL,
    explanation VARCHAR(500) NOT NULL,
    discrepancy_amount NUMERIC(19, 2),
    discrepancy_currency VARCHAR(3),
    date_difference DATE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP WITH TIME ZONE,
    FOREIGN KEY (account_id) REFERENCES account(id),
    FOREIGN KEY (internal_transaction_id) REFERENCES internal_transaction(id),
    FOREIGN KEY (external_transaction_id) REFERENCES external_transaction(id)
);

CREATE INDEX IF NOT EXISTS idx_reconciliation_account ON reconciliation_result(account_id);
CREATE INDEX IF NOT EXISTS idx_reconciliation_status ON reconciliation_result(status);
CREATE INDEX IF NOT EXISTS idx_reconciliation_created ON reconciliation_result(created_at);
CREATE INDEX IF NOT EXISTS idx_reconciliation_internal_txn ON reconciliation_result(internal_transaction_id);

CREATE TABLE anomaly_record (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    transaction_id UUID NOT NULL,
    rule_id VARCHAR(50) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    explanation VARCHAR(500) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (transaction_id) REFERENCES internal_transaction(id)
);

CREATE INDEX IF NOT EXISTS idx_anomaly_transaction ON anomaly_record(transaction_id);
CREATE INDEX IF NOT EXISTS idx_anomaly_severity ON anomaly_record(severity);
CREATE INDEX IF NOT EXISTS idx_anomaly_rule ON anomaly_record(rule_id);
CREATE INDEX IF NOT EXISTS idx_anomaly_created ON anomaly_record(created_at);
CREATE INDEX IF NOT EXISTS idx_anomaly_transaction_rule ON anomaly_record(transaction_id, rule_id);
