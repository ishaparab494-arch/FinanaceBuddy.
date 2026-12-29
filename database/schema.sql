-- ============================================================
-- FINANCE BUDDY - DATABASE SCHEMA
-- ============================================================
-- This file creates the database and all tables Finance Buddy
-- needs for the current phase: Users, Expenses, Goals.
-- (Lessons / Quiz tables will be added later when we build Coach.)
-- ============================================================

CREATE DATABASE IF NOT EXISTS finance_buddy;
USE finance_buddy;

-- ------------------------------------------------------------
-- USERS TABLE
-- Stores the info collected on the Register screen.
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    user_id         INT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(100) NOT NULL,
    age             INT NOT NULL,
    earning_status  VARCHAR(20)  NOT NULL,   -- 'ALLOWANCE', 'EARNING', 'STARTING'
    income          DECIMAL(10,2) NOT NULL DEFAULT 0,
    username        VARCHAR(50) NOT NULL UNIQUE,
    password        VARCHAR(100) NOT NULL,   -- plain text for now (college project scope)
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ------------------------------------------------------------
-- EXPENSES TABLE
-- Every expense a user logs. category is free text for now
-- (Food, Travel, Shopping, Other, etc.)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS expenses (
    expense_id      INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT NOT NULL,
    category        VARCHAR(50) NOT NULL,
    amount          DECIMAL(10,2) NOT NULL,
    expense_date    DATE NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- GOALS TABLE
-- Savings goals like "Laptop", "Emergency Fund", etc.
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS goals (
    goal_id         INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT NOT NULL,
    goal_name       VARCHAR(100) NOT NULL,
    target_amount   DECIMAL(10,2) NOT NULL,
    saved_amount    DECIMAL(10,2) NOT NULL DEFAULT 0,
    target_date     DATE,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- Helpful index: most queries will filter expenses/goals by user
-- ------------------------------------------------------------
CREATE INDEX idx_expenses_user ON expenses(user_id);
CREATE INDEX idx_goals_user ON goals(user_id);
