CREATE TABLE transactions (
    id UUID PRIMARY KEY,
    account_id VARCHAR(64) NOT NULL,
    booked_on DATE NOT NULL,
    amount NUMERIC(19, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_transactions_booked_on ON transactions (booked_on);
CREATE INDEX idx_transactions_account_booked ON transactions (account_id, booked_on);
