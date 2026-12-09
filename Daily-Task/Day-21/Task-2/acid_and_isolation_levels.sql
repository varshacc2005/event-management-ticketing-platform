-- ============================================================================
-- Day 21 - Task 2: ACID Properties & Isolation Levels Awareness
-- Domain: Event Management & Ticketing Platform
-- ============================================================================

PRAGMA foreign_keys = ON;

-- ----------------------------------------------------------------------------
-- Durability & Write-Ahead Logging (WAL) Awareness
-- In SQLite, synchronous = FULL ensures committed transactions are flushed to
-- disk before COMMIT returns, upholding Durability (D in ACID).
-- ----------------------------------------------------------------------------
PRAGMA synchronous = FULL;
PRAGMA read_uncommitted = OFF;

DROP TABLE IF EXISTS isolation_levels_reference;
DROP TABLE IF EXISTS ticket_wallet;

-- ----------------------------------------------------------------------------
-- 1. Consistency (C) & Atomicity (A) Demo Table
--    CHECK (balance >= 0) enforces a valid invariant across transactions.
-- ----------------------------------------------------------------------------
CREATE TABLE ticket_wallet (
    wallet_id  INTEGER PRIMARY KEY AUTOINCREMENT,
    owner_name TEXT NOT NULL UNIQUE,
    balance    REAL NOT NULL CHECK (balance >= 0)
);

INSERT INTO ticket_wallet (owner_name, balance) VALUES
    ('Aarav', 5000.00),
    ('Platform Escrow', 0.00);

-- Atomic transfer: debit Aarav, credit Platform Escrow
BEGIN IMMEDIATE TRANSACTION;

UPDATE ticket_wallet SET balance = balance - 1500.00 WHERE owner_name = 'Aarav';
UPDATE ticket_wallet SET balance = balance + 1500.00 WHERE owner_name = 'Platform Escrow';

COMMIT;

SELECT 'WALLET AFTER ATOMIC TRANSFER' AS stage, wallet_id, owner_name, balance
FROM ticket_wallet;

-- ----------------------------------------------------------------------------
-- 2. Isolation Levels & Concurrency Anomalies Reference Matrix
--    Documents ANSI SQL-92 isolation levels and which anomalies each prevents.
-- ----------------------------------------------------------------------------
CREATE TABLE isolation_levels_reference (
    isolation_level     TEXT PRIMARY KEY,
    dirty_read          TEXT NOT NULL,
    non_repeatable_read TEXT NOT NULL,
    phantom_read        TEXT NOT NULL,
    typical_use_case    TEXT NOT NULL
);

INSERT INTO isolation_levels_reference VALUES
    ('READ UNCOMMITTED', 'Possible',     'Possible',     'Possible',     'Approximate analytics / dirty counts'),
    ('READ COMMITTED',   'Prevented',    'Possible',     'Possible',     'Default in PostgreSQL, Oracle, SQL Server'),
    ('REPEATABLE READ',  'Prevented',    'Prevented',    'Possible*',    'Default in MySQL InnoDB (*InnoDB prevents phantoms via gap locks)'),
    ('SERIALIZABLE',     'Prevented',    'Prevented',    'Prevented',    'Default in SQLite; strict seat inventory & financial ledgers');

SELECT isolation_level, dirty_read, non_repeatable_read, phantom_read, typical_use_case
FROM isolation_levels_reference;

-- Check active SQLite transaction/isolation settings
PRAGMA synchronous;
PRAGMA read_uncommitted;
