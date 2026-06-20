CREATE TABLE IF NOT EXISTS nbp_exchange_rate_query (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    currency TEXT NOT NULL,
    start_date TEXT NOT NULL,
    end_date TEXT NOT NULL,
    exchange_rate REAL NOT NULL,
    query_date_time TEXT NOT NULL
);
