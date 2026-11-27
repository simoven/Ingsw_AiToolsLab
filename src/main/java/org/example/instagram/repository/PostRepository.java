package org.example.instagram.repository;

import org.example.instagram.config.DataAccessException;
import org.example.instagram.config.Database;
import org.example.instagram.model.Post;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Persistence for posts and likes.
 */
public class PostRepository {

    private static final String POST_COLUMNS = """
            SELECT p.id, p.author, p.image_file,
                   (SELECT COUNT(*) FROM likes l WHERE l.post_id = p.id) AS like_count,
                   EXISTS (SELECT 1 FROM likes l WHERE l.post_id = p.id AND l.username = ?) AS liked_by_viewer
            FROM posts p
            """;

    private final Database database;

    public PostRepository(Database database) {
        this.database = database;
    }

    public long insert(String author, String imageFileName) {
        String sql = "INSERT INTO posts (author, image_file) VALUES (?, ?)";
        try (Connection connection = database.open();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, author);
            statement.setString(2, imageFileName);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getLong(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Cannot save post", e);
        }
    }

    /** Posts by the users that {@code viewer} follows, newest first. */
    public List<Post> findFeed(String viewer) {
        String sql = POST_COLUMNS + """
                WHERE p.author IN (SELECT followee FROM follows WHERE follower = ?)
                ORDER BY p.id DESC
                """;
        return query(sql, viewer, viewer);
    }

    /** Posts published by {@code author}, newest first. */
    public List<Post> findByAuthor(String author, String viewer) {
        String sql = POST_COLUMNS + """
                WHERE p.author = ?
                ORDER BY p.id DESC
                """;
        return query(sql, viewer, author);
    }

    public void like(long postId, String username) {
        executeUpdate("INSERT OR IGNORE INTO likes (post_id, username) VALUES (?, ?)", postId, username);
    }

    public void unlike(long postId, String username) {
        executeUpdate("DELETE FROM likes WHERE post_id = ? AND username = ?", postId, username);
    }

    private List<Post> query(String sql, String viewer, String param) {
        List<Post> posts = new ArrayList<>();
        try (Connection connection = database.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, viewer);
            statement.setString(2, param);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    posts.add(new Post(
                            rs.getLong("id"),
                            rs.getString("author"),
                            rs.getString("image_file"),
                            rs.getInt("like_count"),
                            rs.getInt("liked_by_viewer") == 1));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Cannot load posts", e);
        }
        return posts;
    }

    private void executeUpdate(String sql, long postId, String username) {
        try (Connection connection = database.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, postId);
            statement.setString(2, username);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Cannot update likes", e);
        }
    }
}
