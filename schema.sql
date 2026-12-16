-- Error 404: Reality Not Found
-- SQLite Database Schema

PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS categories (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    name        TEXT    NOT NULL UNIQUE,
    description TEXT
);

CREATE TABLE IF NOT EXISTS error_reports (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    error_code  TEXT    NOT NULL UNIQUE,
    title       TEXT    NOT NULL,
    description TEXT,
    category_id INTEGER NOT NULL,
    severity    TEXT    NOT NULL
                CHECK (severity IN (
                    'Minor', 'Major', 'Critical', 'Reality Collapse'
                )),
    status      TEXT    NOT NULL DEFAULT 'Reported'
                CHECK (status IN (
                    'Reported', 'Investigating', 'Resolved'
                )),
    created_at  TEXT    NOT NULL
                DEFAULT (datetime('now', 'localtime')),
    FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE IF NOT EXISTS error_activity (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    report_id   INTEGER NOT NULL,
    event_type  TEXT    NOT NULL
                CHECK (event_type IN (
                    'Created', 'Updated', 'Status Changed'
                )),
    note        TEXT,
    occurred_at TEXT    NOT NULL
                DEFAULT (datetime('now', 'localtime')),
    FOREIGN KEY (report_id) REFERENCES error_reports(id)
                ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_error_reports_severity    ON error_reports(severity);
CREATE INDEX IF NOT EXISTS idx_error_reports_status      ON error_reports(status);
CREATE INDEX IF NOT EXISTS idx_error_activity_report_id  ON error_activity(report_id);
