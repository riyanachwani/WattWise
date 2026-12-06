-- WattWise database schema (MySQL 8)
-- Run with: mysql -u <user> -p < database/schema.sql

CREATE DATABASE IF NOT EXISTS WattWise;
USE WattWise;

-- Registered users. Passwords are stored as salted PBKDF2 hashes.
CREATE TABLE IF NOT EXISTS signup (
  name     VARCHAR(100) NOT NULL,
  email    VARCHAR(150) NOT NULL PRIMARY KEY,
  password VARCHAR(255) NOT NULL
);

-- Appliances a user runs, how many hours a day they are on and their power rating.
CREATE TABLE IF NOT EXISTS powerconsumed (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  email       VARCHAR(150) NOT NULL,
  name        VARCHAR(100) NOT NULL,
  consumption DOUBLE       NOT NULL,
  watts       DOUBLE       NULL,
  CONSTRAINT fk_powerconsumed_user FOREIGN KEY (email)
    REFERENCES signup (email) ON DELETE CASCADE
);

-- The latest meter reading and bill for each user.
CREATE TABLE IF NOT EXISTS cost (
  email      VARCHAR(150) NOT NULL PRIMARY KEY,
  units      DOUBLE       NOT NULL,
  total_cost DOUBLE       NOT NULL,
  CONSTRAINT fk_cost_user FOREIGN KEY (email)
    REFERENCES signup (email) ON DELETE CASCADE
);

-- Every saved meter reading, for the monthly history chart.
CREATE TABLE IF NOT EXISTS bill_history (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  email       VARCHAR(150) NOT NULL,
  recorded_on DATE         NOT NULL,
  units       DOUBLE       NOT NULL,
  total_cost  DOUBLE       NOT NULL,
  CONSTRAINT fk_bill_history_user FOREIGN KEY (email)
    REFERENCES signup (email) ON DELETE CASCADE
);
