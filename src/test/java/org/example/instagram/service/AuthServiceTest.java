package org.example.instagram.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthServiceTest {

    @TempDir
    Path tempDir;

    private AppServices services;

    @BeforeEach
    void setUp() {
        services = AppServices.create(tempDir);
    }

    @Test
    void signUpThenLogInWithCorrectPassword() {
        services.auth().signUp("Alice", "secret1");

        assertEquals("alice", services.auth().logIn("ALICE ", "secret1").username());
    }

    @Test
    void wrongPasswordIsRejectedWithGenericMessage() {
        services.auth().signUp("bob", "secret1");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> services.auth().logIn("bob", "wrong-password"));
        assertEquals("Invalid username or password", ex.getMessage());
    }

    @Test
    void unknownUserIsRejectedWithSameMessage() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> services.auth().logIn("nobody", "secret1"));
        assertEquals("Invalid username or password", ex.getMessage());
    }

    @Test
    void duplicateUsernameIsRejected() {
        services.auth().signUp("carol", "secret1");

        assertThrows(IllegalArgumentException.class, () -> services.auth().signUp("CAROL", "another1"));
    }

    @Test
    void invalidUsernameAndShortPasswordAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> services.auth().signUp("ab", "secret1"));
        assertThrows(IllegalArgumentException.class, () -> services.auth().signUp("bad name", "secret1"));
        assertThrows(IllegalArgumentException.class, () -> services.auth().signUp("dave", "123"));
    }

    @Test
    void passwordIsNotStoredInPlainText() throws Exception {
        services.auth().signUp("erin", "plainSecret");

        byte[] raw = Files.readAllBytes(tempDir.resolve("instagram.db"));
        assertFalse(new String(raw, StandardCharsets.ISO_8859_1).contains("plainSecret"));
        assertEquals("erin", services.auth().logIn("erin", "plainSecret").username());
    }
}
