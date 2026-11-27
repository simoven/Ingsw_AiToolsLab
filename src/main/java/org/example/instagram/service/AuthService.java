package org.example.instagram.service;

import org.example.instagram.model.User;
import org.example.instagram.repository.UserRepository;

import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Sign-up and log-in rules. Validation failures are reported with {@link IllegalArgumentException}
 * whose message is safe to show to the user.
 */
public class AuthService {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("[a-z0-9_]{3,20}");
    private static final int MIN_PASSWORD_LENGTH = 6;

    private final UserRepository users;

    public AuthService(UserRepository users) {
        this.users = users;
    }

    public User signUp(String rawUsername, String password) {
        String username = normalizeUsername(rawUsername);
        validatePassword(password);
        if (users.exists(username)) {
            throw new IllegalArgumentException("Username is already taken");
        }
        users.insert(username, PasswordHasher.hash(password));
        return new User(username);
    }

    public User logIn(String rawUsername, String password) {
        String username = normalizeUsername(rawUsername);
        Optional<String> stored = users.findPasswordHash(username);
        if (password == null || stored.isEmpty() || !PasswordHasher.matches(password, stored.get())) {
            throw new IllegalArgumentException("Invalid username or password");
        }
        return new User(username);
    }

    static String normalizeUsername(String raw) {
        String username = raw == null ? "" : raw.trim().toLowerCase();
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            throw new IllegalArgumentException(
                    "Username must be 3-20 characters: letters, digits or underscore");
        }
        return username;
    }

    private static void validatePassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
        }
    }
}
