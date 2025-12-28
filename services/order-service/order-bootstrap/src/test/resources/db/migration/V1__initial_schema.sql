-- order-bootstrap/src/main/resources/db/migration/V1__initial_schema.sql

-- Table: orders
CREATE TABLE orders (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL,
    status VARCHAR(20) NOT NULL,
    total_amount DECIMAL(19, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    version BIGINT DEFAULT 0
);

-- Index on customer_id for fast lookups
CREATE INDEX idx_orders_customer_id ON orders(customer_id);

-- Index on status for filtering
CREATE INDEX idx_orders_status ON orders(status);

-- Index on created_at for sorting
CREATE INDEX idx_orders_created_at ON orders(created_at DESC);

-- Table: order_items
CREATE TABLE order_items (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL,
    product_id UUID NOT NULL,
    product_name VARCHAR(255) NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    unit_price DECIMAL(19, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    subtotal DECIMAL(19, 2) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    version BIGINT DEFAULT 0,
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id)
        REFERENCES orders(id) ON DELETE CASCADE
);

-- Index on order_id for fast joins
CREATE INDEX idx_order_items_order_id ON order_items(order_id);

-- Index on product_id for analytics
CREATE INDEX idx_order_items_product_id ON order_items(product_id);

-- Comments for documentation
COMMENT ON TABLE orders IS 'Stores customer orders';
COMMENT ON TABLE order_items IS 'Stores individual items within orders';

COMMENT ON COLUMN orders.status IS 'Order status: PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED';
COMMENT ON COLUMN orders.version IS 'Optimistic locking version';