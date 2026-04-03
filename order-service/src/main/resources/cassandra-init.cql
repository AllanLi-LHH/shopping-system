-- Create keyspace if it doesn't exist
CREATE KEYSPACE IF NOT EXISTS order_keyspace
WITH replication = {
    'class': 'SimpleStrategy',
    'replication_factor': 1
};

-- Use the keyspace
USE order_keyspace;

-- Create user defined type for order items
CREATE TYPE IF NOT EXISTS order_item (
    item_id bigint,
    item_name text,
    quantity int,
    price decimal,
    subtotal decimal
);

-- Create orders table
CREATE TABLE IF NOT EXISTS orders (
    id bigint PRIMARY KEY,
    user_id bigint,
    status text,
    total_amount decimal,
    items list<frozen<order_item>>,
    shipping_address text,
    billing_address text,
    created_at timestamp,
    updated_at timestamp
);

-- Create index on user_id for querying orders by user
CREATE INDEX IF NOT EXISTS orders_user_id_idx ON orders (user_id);
