CREATE SCHEMA IF NOT EXISTS accounts;
CREATE SCHEMA IF NOT EXISTS cash;
CREATE SCHEMA IF NOT EXISTS transfer;
CREATE SCHEMA IF NOT EXISTS notifications;

CREATE TABLE IF NOT EXISTS accounts.accounts (
    id BIGSERIAL PRIMARY KEY,
    login VARCHAR(255) NOT NULL UNIQUE,
    full_name VARCHAR(255) NOT NULL,
    birth_date DATE NOT NULL,
    balance NUMERIC(19, 2) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);

INSERT INTO accounts.accounts (login, full_name, birth_date, balance, version)
VALUES
    ('ivan', 'Ivan Ivanov', '1990-01-01', 1000.00, 0),
    ('petr', 'Petr Petrov', '1992-02-02', 500.00, 0),
    ('anna', 'Anna Smirnova', '1995-03-03', 700.00, 0)
ON CONFLICT (login) DO NOTHING;

CREATE TABLE IF NOT EXISTS accounts.outbox_events (
    id BIGSERIAL PRIMARY KEY,
    event_type VARCHAR(100) NOT NULL,
    payload TEXT NOT NULL,
    status VARCHAR(50) NOT NULL,
    attempts INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_accounts_outbox_events_status_attempts
    ON accounts.outbox_events (status, attempts);

CREATE TABLE IF NOT EXISTS notifications.notifications (
    id BIGSERIAL PRIMARY KEY,
    recipient_login VARCHAR(100) NOT NULL,
    type VARCHAR(100) NOT NULL,
    message TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS cash.cash_operations (
    id BIGSERIAL PRIMARY KEY,
    login VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL,
    amount NUMERIC(19, 2) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'COMPLETED',
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_cash_operations_login
    ON cash.cash_operations (login);

CREATE TABLE IF NOT EXISTS cash.outbox_events (
    id BIGSERIAL PRIMARY KEY,
    event_type VARCHAR(100) NOT NULL,
    payload TEXT NOT NULL,
    status VARCHAR(50) NOT NULL,
    attempts INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_cash_outbox_events_status_attempts
    ON cash.outbox_events (status, attempts);

CREATE TABLE IF NOT EXISTS transfer.transfer_operations (
    id BIGSERIAL PRIMARY KEY,
    from_login VARCHAR(100) NOT NULL,
    to_login VARCHAR(100) NOT NULL,
    amount NUMERIC(19, 2) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'COMPLETED',
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_transfer_operations_from_login
    ON transfer.transfer_operations (from_login);
CREATE INDEX IF NOT EXISTS idx_transfer_operations_to_login
    ON transfer.transfer_operations (to_login);

CREATE TABLE IF NOT EXISTS transfer.outbox_events (
    id BIGSERIAL PRIMARY KEY,
    event_type VARCHAR(100) NOT NULL,
    payload TEXT NOT NULL,
    status VARCHAR(50) NOT NULL,
    attempts INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_transfer_outbox_events_status_attempts
    ON transfer.outbox_events (status, attempts);
