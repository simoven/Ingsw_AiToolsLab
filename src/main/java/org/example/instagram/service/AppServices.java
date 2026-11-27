package org.example.instagram.service;

import org.example.instagram.config.Database;
import org.example.instagram.repository.PostRepository;
import org.example.instagram.repository.UserRepository;

import java.nio.file.Path;

/**
 * Groups the application services and wires them to the database.
 *
 * @param auth  sign-up and log-in
 * @param users follow graph and discovery
 * @param posts photo publishing, feed, profile posts and likes
 */
public record AppServices(AuthService auth, UserService users, PostService posts) {

    /**
     * Creates the SQLite database under {@code dataDir} and wires all services.
     * Uploaded images are stored in {@code dataDir/uploads}.
     */
    public static AppServices create(Path dataDir) {
        Database database = new Database(dataDir.resolve("instagram.db"));
        UserRepository userRepository = new UserRepository(database);
        PostRepository postRepository = new PostRepository(database);
        return new AppServices(
                new AuthService(userRepository),
                new UserService(userRepository),
                new PostService(postRepository, dataDir.resolve("uploads")));
    }
}
