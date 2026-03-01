-- DynamicIQ Auth Schema (MySQL)
-- Run this if you prefer manual schema over JPA ddl-auto

CREATE DATABASE IF NOT EXISTS dynamiciq_auth
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE dynamiciq_auth;

-- Account table (DO NOT auto-create on signup)
CREATE TABLE IF NOT EXISTS account (
  id CHAR(36) PRIMARY KEY,
  domain VARCHAR(255),
  status VARCHAR(100),
  config JSON,
  additional_properties JSON,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- User table
CREATE TABLE IF NOT EXISTS `user` (
  id CHAR(36) PRIMARY KEY,
  name VARCHAR(255),
  email VARCHAR(255) NOT NULL UNIQUE,
  encoded_password VARCHAR(255),
  phone_number VARCHAR(20),
  account_id CHAR(36),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_user_email (email)
);
