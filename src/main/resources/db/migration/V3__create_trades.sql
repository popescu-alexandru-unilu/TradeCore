CREATE TABLE trades (
id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
buy_order_id BIGINT  NOT NULL REFERENCES orders(id),
sell_order_id BIGINT NOT NULL REFERENCES orders(id),
quantity NUMERIC(19,4) NOT NULL,
execution_price NUMERIC(19,4) NOT NULL,
executed_at TIMESTAMPTZ NOT NULL,

 CONSTRAINT quantity_positive CHECK (quantity > 0),
 CONSTRAINT execution_price_positive CHECK (execution_price > 0),
 CONSTRAINT distinct_orders CHECK (buy_order_id <> sell_order_id)

);