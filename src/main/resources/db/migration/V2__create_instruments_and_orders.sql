CREATE TABLE instruments(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    symbol VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(255)NOT NULL
);

CREATE TABLE orders(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    account_id BIGINT NOT NULL REFERENCES accounts(id),
    instrument_id BIGINT NOT NULL REFERENCES instruments(id),
    side  VARCHAR(4)NOT NULL,
    status  VARCHAR(18) NOT NULL DEFAULT 'PENDING',
    quantity NUMERIC(19, 4) NOT NULL,
    filled_quantity NUMERIC(19, 4) NOT NULL DEFAULT 0,
    limit_price NUMERIC(19, 4) NOT NULL,
      CONSTRAINT quantity_nonnegative
        CHECK (quantity > 0),

    CONSTRAINT filled_quantity_nonnegative
        CHECK (filled_quantity >= 0),

    CONSTRAINT filled_within_quantity
        CHECK (filled_quantity <= quantity),
    CONSTRAINT price_positive CHECK (limit_price > 0),
   CONSTRAINT valid_side CHECK (side IN ('BUY', 'SELL')),
   CONSTRAINT  valid_status CHECK( status IN ('PENDING', 'PARTIALLY_FILLED', 'FILLED', 'CANCELLED'))  
    
);