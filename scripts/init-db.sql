-- Initialize Smart Delivery System Database
-- This script sets up the database schema for all microservices

-- Create schemas for each service
CREATE SCHEMA IF NOT EXISTS user_service;

CREATE SCHEMA IF NOT EXISTS restaurant_service;

CREATE SCHEMA IF NOT EXISTS order_service;

CREATE SCHEMA IF NOT EXISTS payment_service;

-- Grant permissions
GRANT ALL PRIVILEGES ON SCHEMA user_service TO postgres;

GRANT ALL PRIVILEGES ON SCHEMA restaurant_service TO postgres;

GRANT ALL PRIVILEGES ON SCHEMA order_service TO postgres;

GRANT ALL PRIVILEGES ON SCHEMA payment_service TO postgres;