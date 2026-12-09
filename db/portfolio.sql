-- =====================================================================
--  Инвестиционно портфолио — схема и примерни данни
--
--  От този файл се създава portfolio.db в главната папка на проекта.
--  Всички цени и сделки са ИЗМИСЛЕНИ — само за демонстрация.
--
--  Пресъздаване на базата (от главната папка на проекта):
--      sqlite3 portfolio.db < db/portfolio.sql
--  ВНИМАНИЕ: изтрива и създава таблиците наново!
-- =====================================================================

PRAGMA foreign_keys = OFF;

DROP TABLE IF EXISTS Transactions;
DROP TABLE IF EXISTS Assets;
DROP TABLE IF EXISTS AssetTypes;
DROP TABLE IF EXISTS Users;

PRAGMA foreign_keys = ON;

-- ---------------------------------------------------------------------
-- Потребители. Status: 'admin' (поддържа активите и цените)
--                      'client' (води собственото си портфолио)
-- ---------------------------------------------------------------------
CREATE TABLE Users (
    UserID    INTEGER PRIMARY KEY AUTOINCREMENT,
    UserName  TEXT    NOT NULL UNIQUE,
    Password  TEXT    NOT NULL,
    FullName  TEXT    NOT NULL,
    Status    TEXT    NOT NULL DEFAULT 'client'
                      CHECK (Status IN ('admin', 'client'))
);

-- ---------------------------------------------------------------------
-- Видове активи (за JComboBox / филтър)
-- ---------------------------------------------------------------------
CREATE TABLE AssetTypes (
    TypeID  INTEGER PRIMARY KEY AUTOINCREMENT,
    Name    TEXT    NOT NULL UNIQUE
);

-- ---------------------------------------------------------------------
-- Активи — каталог на инструментите, в които може да се инвестира.
-- CurrentPrice е последната известна цена (въвежда се ръчно от admin).
-- ---------------------------------------------------------------------
CREATE TABLE Assets (
    AssetID       INTEGER PRIMARY KEY AUTOINCREMENT,
    Symbol        TEXT    NOT NULL UNIQUE,
    Name          TEXT    NOT NULL,
    TypeID        INTEGER NOT NULL REFERENCES AssetTypes(TypeID),
    Currency      TEXT    NOT NULL DEFAULT 'EUR',
    CurrentPrice  REAL    NOT NULL DEFAULT 0 CHECK (CurrentPrice >= 0),
    PriceUpdated  TEXT                         -- дата 'YYYY-MM-DD'
);

-- ---------------------------------------------------------------------
-- Сделки — всяка покупка/продажба на потребител.
-- Наличността (колко бройки държи) = SUM(BUY) - SUM(SELL) по актив.
-- ---------------------------------------------------------------------
CREATE TABLE Transactions (
    TransactionID  INTEGER PRIMARY KEY AUTOINCREMENT,
    UserID         INTEGER NOT NULL REFERENCES Users(UserID) ON DELETE CASCADE,
    AssetID        INTEGER NOT NULL REFERENCES Assets(AssetID),
    Type           TEXT    NOT NULL CHECK (Type IN ('BUY', 'SELL')),
    Quantity       REAL    NOT NULL CHECK (Quantity > 0),
    Price          REAL    NOT NULL CHECK (Price >= 0),   -- цена за 1 брой
    Fee            REAL    NOT NULL DEFAULT 0 CHECK (Fee >= 0),
    TradeDate      TEXT    NOT NULL,                      -- 'YYYY-MM-DD'
    Note           TEXT
);

CREATE INDEX idx_tx_user  ON Transactions(UserID);
CREATE INDEX idx_tx_asset ON Transactions(AssetID);

-- =====================================================================
--  Примерни данни
-- =====================================================================

INSERT INTO Users (UserName, Password, FullName, Status) VALUES
    ('admin', 'admin123', 'Администратор',      'admin'),
    ('ivan',  '1234',     'Иван Петров',        'client'),
    ('maria', '1234',     'Мария Георгиева',    'client');

INSERT INTO AssetTypes (Name) VALUES
    ('Акции'),            -- 1
    ('ETF'),              -- 2
    ('Криптовалути'),     -- 3
    ('Облигации'),        -- 4
    ('Благородни метали');-- 5

INSERT INTO Assets (Symbol, Name, TypeID, Currency, CurrentPrice, PriceUpdated) VALUES
    ('AAPL',  'Apple Inc.',                         1, 'USD',   238.50, '2026-12-01'),
    ('MSFT',  'Microsoft Corp.',                    1, 'USD',   462.10, '2026-12-01'),
    ('NVDA',  'NVIDIA Corp.',                       1, 'USD',   171.30, '2026-12-01'),
    ('SAP',   'SAP SE',                             1, 'EUR',   231.40, '2026-12-01'),
    ('VWCE',  'Vanguard FTSE All-World ETF',        2, 'EUR',   142.80, '2026-12-01'),
    ('CSPX',  'iShares Core S&P 500 ETF',           2, 'USD',   672.25, '2026-12-01'),
    ('SOFIX', 'Фонд, следващ индекса SOFIX',        2, 'EUR',     3.15, '2026-12-01'),
    ('BTC',   'Bitcoin',                            3, 'EUR', 81450.00, '2026-12-01'),
    ('ETH',   'Ethereum',                           3, 'EUR',  3120.00, '2026-12-01'),
    ('BGB30', 'ДЦК България 2030',                  4, 'EUR',   101.20, '2026-12-01'),
    ('XAU',   'Злато (1 тройунция)',                5, 'EUR',  2580.00, '2026-12-01');

INSERT INTO Transactions (UserID, AssetID, Type, Quantity, Price, Fee, TradeDate, Note) VALUES
    -- Иван: дългосрочни ETF + малко крипто
    (2,  5, 'BUY',   20,    118.40, 1.50, '2025-02-10', 'Месечна инвестиция'),
    (2,  5, 'BUY',   15,    124.90, 1.50, '2025-06-12', 'Месечна инвестиция'),
    (2,  5, 'BUY',   10,    133.20, 1.50, '2025-11-05', NULL),
    (2,  6, 'BUY',    4,    590.00, 2.00, '2025-03-18', NULL),
    (2,  8, 'BUY',    0.05, 62000.00, 5.00, '2025-04-01', 'Първа покупка крипто'),
    (2,  8, 'SELL',   0.02, 88500.00, 5.00, '2025-12-20', 'Частична печалба'),
    (2,  9, 'BUY',    1.2,  2450.00, 3.00, '2025-08-14', NULL),
    (2, 10, 'BUY',   30,     99.80, 0.00, '2026-01-15', 'Купон 4% годишно'),
    -- Мария: отделни акции + злато
    (3,  1, 'BUY',   10,    189.00, 1.00, '2025-01-22', NULL),
    (3,  2, 'BUY',    5,    410.50, 1.00, '2025-02-03', NULL),
    (3,  3, 'BUY',   25,    118.70, 1.00, '2025-04-09', 'Купено при спад'),
    (3,  3, 'SELL',  10,    182.40, 1.00, '2026-06-30', NULL),
    (3,  4, 'BUY',    8,    205.00, 1.00, '2025-09-17', NULL),
    (3, 11, 'BUY',    1,   2210.00, 15.00, '2025-05-28', 'Физическо злато'),
    (3,  7, 'BUY', 1000,      2.40, 2.00, '2025-10-01', 'БФБ'),
    (3,  1, 'BUY',    5,    221.00, 1.00, '2026-03-11', NULL);
