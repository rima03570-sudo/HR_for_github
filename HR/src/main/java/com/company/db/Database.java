package com.company.db;

import com.company.exception.DatabaseException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Opens connections to the SQLite database file {@code company.db}
 * and creates the schema on first run.
 */
public class Database {
    private static final String URL = "jdbc:sqlite:company.db";

    private Database() { }

    /**
     * Opens a new connection with foreign keys enabled.
     * The caller must close it (use try-with-resources).
     *
     * @return an open JDBC connection
     * @throws DatabaseException if the database cannot be reached
     */
    public static Connection connect() throws DatabaseException {
        try {
            Connection c = DriverManager.getConnection(URL);
            try (Statement s = c.createStatement()) {
                s.execute("PRAGMA foreign_keys = ON");
            }
            return c;
        } catch (SQLException e) {
            throw new DatabaseException("Cannot connect to the database", e);
        }
    }

    /**
     * Creates all tables if they do not exist yet.
     * Tables: equipment, projects, tasks (child of projects) and technicians.
     *
     * @throws DatabaseException if a table cannot be created
     */
    public static void init() throws DatabaseException {
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute("""
                CREATE TABLE IF NOT EXISTS equipment (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    category TEXT NOT NULL CHECK (category IN ('Camera','Cable')),
                    name TEXT NOT NULL,
                    quantity INTEGER NOT NULL DEFAULT 0 CHECK (quantity >= 0),
                    price REAL NOT NULL DEFAULT 0 CHECK (price >= 0),
                    type TEXT,
                    extra TEXT
                )""");
            s.execute("""
                CREATE TABLE IF NOT EXISTS projects (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    location TEXT
                )""");
            s.execute("""
                CREATE TABLE IF NOT EXISTS tasks (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    project_id INTEGER NOT NULL,
                    description TEXT NOT NULL,
                    technician TEXT,
                    percent INTEGER NOT NULL DEFAULT 0 CHECK (percent BETWEEN 0 AND 100),
                    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
                )""");
            s.execute("""
                CREATE TABLE IF NOT EXISTS technicians (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    phone TEXT,
                    specialty TEXT
                )""");
        } catch (SQLException e) {
            throw new DatabaseException("Cannot create the database tables", e);
        }
    }
}
