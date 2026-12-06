package com.error404.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

    private static final String DB_URL = "jdbc:sqlite:reality.db";
    private static Connection connection;

    public static boolean initialize() {
        try {
            openConnection();
            enableForeignKeys();
            createTables();
            createIndexes();
            seedCategories();
            System.out.println("[DB] Initialization complete.");
            return true;
        } catch (SQLException e) {
            System.err.println("[DB] Database initialization failed: " + e.getMessage());
            return false;
        }
    }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            openConnection();
            enableForeignKeys();
        }
        return connection;
    }

    private static void openConnection() throws SQLException {
        connection = DriverManager.getConnection(DB_URL);
        System.out.println("[DB] Connected to: " + DB_URL);
    }

    private static void enableForeignKeys() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }
    }

    private static void createTables() throws SQLException {
        try (Statement stmt = connection.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS categories (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    name        TEXT    NOT NULL UNIQUE,
                    description TEXT
                )
                """);

            stmt.execute("""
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
                )
                """);

            stmt.execute("""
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
                )
                """);

            System.out.println("[DB] Tables verified.");
        }
    }

    private static void createIndexes() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_error_reports_severity ON error_reports(severity)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_error_reports_status   ON error_reports(status)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_error_activity_report_id ON error_activity(report_id)");
            System.out.println("[DB] Indexes verified.");
        }
    }

    private static void seedCategories() throws SQLException {
        String[][] categories = {
            { "Time",             "Temporal anomalies: missing Mondays, duplicate Tuesdays, Fridays that arrive late" },
            { "Motivation",       "Drive.exe not found, ambition underflow errors, productivity null pointer exceptions" },
            { "Human Behaviour",  "Unexpected user actions, social protocol violations, irrational decision trees" },
            { "Objects",          "Physical items failing to behave as documented: keys vanishing, pens running dry mid-exam" },
            { "Reality",          "Core reality fabric issues: texture glitches, physics bugs, déjà vu buffer overflows" }
        };

        String sql = "INSERT OR IGNORE INTO categories (name, description) VALUES (?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            int inserted = 0;
            for (String[] category : categories) {
                ps.setString(1, category[0]);
                ps.setString(2, category[1]);
                inserted += ps.executeUpdate();
            }
            if (inserted > 0) {
                System.out.println("[DB] Seeded " + inserted + " category/categories.");
            } else {
                System.out.println("[DB] Categories already present. Seed skipped.");
            }
        }
    }
}
