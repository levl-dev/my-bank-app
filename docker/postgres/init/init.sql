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
