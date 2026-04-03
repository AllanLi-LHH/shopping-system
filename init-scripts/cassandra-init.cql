-- Create keyspace
CREATE KEYSPACE IF NOT EXISTS order_keyspace 
WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1};

-- Create user-defined type for order items
CREATE TYPE IF NOT EXISTS order_keyspace.order_item (
    item_id bigint,
    item_name text,
    quantity int,
    price decimal,
    subtotal decimal
);

-- Create orders table
CREATE TABLE IF NOT EXISTS order_keyspace.orders (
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

-- Create indexes for common queries
CREATE INDEX IF NOT EXISTS ON order_keyspace.orders (user_id);
CREATE INDEX IF NOT EXISTS ON order_keyspace.orders (status);
