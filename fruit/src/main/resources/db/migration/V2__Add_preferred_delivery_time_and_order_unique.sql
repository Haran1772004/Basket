-- Add preferred delivery time to users (entity already maps this column)
ALTER TABLE users
    ADD COLUMN preferred_delivery_time VARCHAR(50) NULL AFTER postal_code;

-- Prevent duplicate orders for the same subscription on the same delivery date
ALTER TABLE orders
    ADD UNIQUE KEY unique_subscription_delivery (subscription_id, delivery_date);
