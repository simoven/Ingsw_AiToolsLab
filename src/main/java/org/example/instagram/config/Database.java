package org.example.instagram.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Opens SQLite connections and creates the schema on first use.
 */
public final class Database {

    private final String jdbcUrl;

    public Database(Path databaseFile) {
        try {
            Path parent = databaseFile.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (IOException e) {
            throw new DataAccessException("Cannot create database directory", e);
        }
        this.jdbcUrl = "jdbc:sqlite:" + databaseFile.toAbsolutePath();
        initSchema();
    }

    public Connection open() throws SQLException {
        Connection connection = DriverManager.getConnection(jdbcUrl);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    private void initSchema() {
        String[] ddl = {
                """
                CREATE TABLE IF NOT EXISTS users (
                    username      TEXT PRIMARY KEY,
                    password_hash TEXT NOT NULL,
                    created_at    TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
                )""",
                """
                CREATE TABLE IF NOT EXISTS follows (
                    follower TEXT NOT NULL REFERENCES users(username) ON DELETE CASCADE,
                    followee TEXT NOT NULL REFERENCES users(username) ON DELETE CASCADE,
                    PRIMARY KEY (follower, followee),
                    CHECK (follower <> followee)
                )""",
                """
                CREATE TABLE IF NOT EXISTS posts (
                    id         INTEGER PRIMARY KEY AUTOINCREMENT,
                    author     TEXT NOT NULL REFERENCES users(username) ON DELETE CASCADE,
                    image_file TEXT NOT NULL,
                    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
                )""",
                """
                CREATE TABLE IF NOT EXISTS likes (
                    post_id  INTEGER NOT NULL REFERENCES posts(id) ON DELETE CASCADE,
                    username TEXT NOT NULL REFERENCES users(username) ON DELETE CASCADE,
                    PRIMARY KEY (post_id, username)
                )"""
        };
        try (Connection connection = open(); Statement statement = connection.createStatement()) {
            for (String sql : ddl) {
                statement.execute(sql);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Cannot initialize database schema", e);
        }
    }
}
