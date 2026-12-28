CREATE TABLE accounts (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    balance NUMERIC(19, 4) NOT NULL,
    reserved NUMERIC(19, 4) NOT NULL DEFAULT 0,

    CONSTRAINT balance_nonnegative
        CHECK (balance >= 0),

    CONSTRAINT reserved_nonnegative
        CHECK (reserved >= 0),

    CONSTRAINT reserved_within_balance
        CHECK (reserved <= balance)
);