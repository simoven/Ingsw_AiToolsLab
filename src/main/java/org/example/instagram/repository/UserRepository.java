package org.example.instagram.repository;

import org.example.instagram.config.DataAccessException;
import org.example.instagram.config.Database;
import org.example.instagram.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Persistence for users and the follow graph.
 */
public class UserRepository {

    private final Database database;

    public UserRepository(Database database) {
        this.database = database;
    }

    public boolean exists(String username) {
        return queryOptionalString("SELECT username FROM users WHERE username = ?", username).isPresent();
    }

    public void insert(String username, String passwordHash) {
        executeUpdate("INSERT INTO users (username, password_hash) VALUES (?, ?)", username, passwordHash);
    }

    public Optional<String> findPasswordHash(String username) {
        return queryOptionalString("SELECT password_hash FROM users WHERE username = ?", username);
    }

    public List<User> findAllExcept(String username) {
        List<User> users = new ArrayList<>();
        try (Connection connection = database.open();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT username FROM users WHERE username <> ? ORDER BY username")) {
            statement.setString(1, username);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    users.add(new User(rs.getString("username")));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Cannot load users", e);
        }
        return users;
    }

    public void follow(String follower, String followee) {
        executeUpdate("INSERT OR IGNORE INTO follows (follower, followee) VALUES (?, ?)", follower, followee);
    }

    public void unfollow(String follower, String followee) {
        executeUpdate("DELETE FROM follows WHERE follower = ? AND followee = ?", follower, followee);
    }

    public boolean isFollowing(String follower, String followee) {
        return queryOptionalString(
                "SELECT followee FROM follows WHERE follower = ? AND followee = ?", follower, followee).isPresent();
    }

    /** Usernames that follow the given user. */
    public List<String> findFollowers(String username) {
        return queryStringList(
                "SELECT follower FROM follows WHERE followee = ? ORDER BY follower", username);
    }

    /** Usernames the given user follows. */
    public List<String> findFollowing(String username) {
        return queryStringList(
                "SELECT followee FROM follows WHERE follower = ? ORDER BY followee", username);
    }

    private Optional<String> queryOptionalString(String sql, String... params) {
        try (Connection connection = database.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(rs.getString(1)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Database query failed", e);
        }
    }

    private List<String> queryStringList(String sql, String... params) {
        List<String> values = new ArrayList<>();
        try (Connection connection = database.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    values.add(rs.getString(1));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Database query failed", e);
        }
        return values;
    }

    private void executeUpdate(String sql, String... params) {
        try (Connection connection = database.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Database update failed", e);
        }
    }

    private static void bind(PreparedStatement statement, String... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            statement.setString(i + 1, params[i]);
        }
    }
}
