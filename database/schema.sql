CREATE DATABASE IF NOT EXISTS recharge_db;
USE recharge_db;

CREATE TABLE IF NOT EXISTS plans (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    operator      VARCHAR(20) NOT NULL,
    plan_type     VARCHAR(10) NOT NULL,      -- TALKTIME / DATA / COMBO
    price         DOUBLE      NOT NULL,
    validity_days INT         NOT NULL,
    talktime      DOUBLE      DEFAULT 0,     -- used by TALKTIME plans
    data_gb       DOUBLE      DEFAULT 0      -- used by DATA and COMBO plans
);

CREATE TABLE IF NOT EXISTS recharges (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    txn_id        VARCHAR(20) NOT NULL UNIQUE,
    customer_name VARCHAR(50) NOT NULL,
    mobile        VARCHAR(10) NOT NULL,
    plan_id       INT         NOT NULL,
    amount        DOUBLE      NOT NULL,
    gst           DOUBLE      NOT NULL,
    discount      DOUBLE      NOT NULL,
    total         DOUBLE      NOT NULL,
    created_at    TIMESTAMP   DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (plan_id) REFERENCES plans(id)
);

INSERT INTO plans (operator, plan_type, price, validity_days, talktime, data_gb) VALUES
('Jio',    'TALKTIME', 100, 28,  80, 0),
('Jio',    'DATA',     199, 28,   0, 42),
('Jio',    'COMBO',    299, 28,   0, 56),
('Airtel', 'TALKTIME', 120, 28, 100, 0),
('Airtel', 'DATA',     219, 28,   0, 30),
('Airtel', 'COMBO',    319, 28,   0, 56),
('Vi',     'TALKTIME',  99, 28,  75, 0),
('Vi',     'DATA',     189, 28,   0, 28),
('Vi',     'COMBO',    299, 28,   0, 42),
('BSNL',   'TALKTIME',  90, 30,  70, 0),
('BSNL',   'DATA',     187, 28,   0, 56),
('BSNL',   'COMBO',    247, 30,   0, 50);
