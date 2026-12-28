CREATE TABLE account_holdings(
account_id BIGINT NOT NULL REFERENCES accounts(id),
instrument_id BIGINT NOT NULL REFERENCES instruments(id),
quantity NUMERIC(19,4) NOT NULL DEFAULT 0,
reserved NUMERIC(19,4) NOT NULL DEFAULT 0,
PRIMARY KEY (account_id,instrument_id),

CONSTRAINT valid_holdings CHECK( reserved >= 0 AND reserved <= quantity)
);
