-- V1__initial_schema.sql
-- Initial database schema for Product Service

-- Create categories table
CREATE TABLE categories (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

-- Create products table
CREATE TABLE products (
    id UUID PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description VARCHAR(1000),
    price DECIMAL(10, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'EUR',
    stock INTEGER NOT NULL DEFAULT 0,
    category_id UUID NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES categories(id),
    CONSTRAINT chk_price_positive CHECK (price >= 0),
    CONSTRAINT chk_stock_positive CHECK (stock >= 0),
    CONSTRAINT chk_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'DISCONTINUED'))
);

-- Create indexes
CREATE INDEX idx_product_category ON products(category_id);
CREATE INDEX idx_product_status ON products(status);
CREATE INDEX idx_product_name ON products(name);
CREATE INDEX idx_product_stock ON products(stock);

-- Insert sample categories
INSERT INTO categories (id, name, description) VALUES
    (gen_random_uuid(), 'Laptops', 'Portable computers for business and personal use'),
    (gen_random_uuid(), 'Desktops', 'Desktop computers and workstations'),
    (gen_random_uuid(), 'Accessories', 'Computer accessories and peripherals'),
    (gen_random_uuid(), 'Servers', 'Server hardware and equipment'),
    (gen_random_uuid(), 'Networking', 'Networking equipment and devices');

-- Comments
COMMENT ON TABLE categories IS 'Product categories';
COMMENT ON TABLE products IS 'Products available in the catalog';
COMMENT ON COLUMN products.price IS 'Product price (always positive)';
COMMENT ON COLUMN products.stock IS 'Available quantity in stock';
COMMENT ON COLUMN products.status IS 'Product status: ACTIVE, INACTIVE, or DISCONTINUED';