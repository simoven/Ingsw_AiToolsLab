package org.example.instagram.ui;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.example.instagram.model.User;
import org.example.instagram.service.AppServices;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UiSmokeTest {

    private static final String PNG_1X1 =
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNkYAAAAAYAAjCB0C8AAAAASUVORK5CYII=";

    @TempDir
    Path dir;

    @BeforeAll
    static void startToolkit() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.startup(latch::countDown);
        assertTrue(latch.await(30, TimeUnit.SECONDS));
    }

    private static <T> T onFx(Supplier<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action::get);
        Platform.runLater(task);
        return task.get(30, TimeUnit.SECONDS);
    }

    private static void settle(Parent root) {
        root.applyCss();
        root.layout();
    }

    private static void click(Parent root, String id) throws Exception {
        Button button = (Button) root.lookup("#" + id);
        onFx(() -> {
            button.fire();
            settle(root);
            return null;
        });
    }

    private static boolean containsText(Node node, String text) {
        if (node instanceof Label label && text.equals(label.getText())) {
            return true;
        }
        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                if (containsText(child, text)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Test
    void allScreensLoadAndNavigate() throws Exception {
        AppServices services = AppServices.create(dir.resolve("data"));
        services.auth().signUp("alice", "secret1");
        services.auth().signUp("bob", "secret2");
        services.users().follow("alice", "bob");
        Path img = dir.resolve("photo.png");
        Files.write(img, Base64.getDecoder().decode(PNG_1X1));
        services.posts().createPost("bob", img);

        Parent root = onFx(() -> {
            Stage stage = new Stage();
            new Navigator(stage, services).showMain(new User("alice"));
            Parent scene = (Parent) stage.getScene().getRoot();
            settle(scene);
            return scene;
        });
        StackPane content = (StackPane) root.lookup("#contentArea");

        assertTrue(containsText(content, "Feed"), "feed screen");
        assertTrue(containsText(content, "bob"), "feed shows bob's post author");

        click(root, "exploreButton");
        assertTrue(containsText(content, "Explore people"), "explore screen");

        click(root, "uploadButton");
        assertTrue(containsText(content, "New post"), "upload screen");
        assertTrue(((Button) content.lookup("#publishButton")).isDisabled());

        click(root, "profileButton");
        assertEquals("alice", ((Label) content.lookup("#usernameLabel")).getText());
        assertEquals("0", ((Label) content.lookup("#postCountLabel")).getText());
        assertEquals("0", ((Label) content.lookup("#followerCountLabel")).getText());
        assertEquals("1", ((Label) content.lookup("#followingCountLabel")).getText());
        assertEquals(1, ((ListView<?>) content.lookup("#followingList")).getItems().size());

        click(root, "feedButton");
        assertTrue(containsText(content, "bob"), "feed again");
        assertTrue(containsText(content, "0 likes"), "post starts with zero likes");

        Button like = (Button) content.lookup(".like-button");
        onFx(() -> {
            like.fire();
            settle(root);
            return null;
        });
        assertTrue(containsText(content, "1 like"), "like count updated after liking");
        assertTrue(content.lookup(".like-button-active") != null, "like button shows active state");
    }

    private static Button buttonWithText(Parent root, String text) {
        return root.lookupAll("Button").stream()
                .map(n -> (Button) n)
                .filter(b -> text.equals(b.getText()))
                .findFirst()
                .orElseThrow();
    }

    @Test
    void signUpShowsErrorThenEntersMainScreen() throws Exception {
        AppServices services = AppServices.create(dir.resolve("data"));
        Stage stage = onFx(() -> {
            Stage s = new Stage();
            new Navigator(s, services).showLogin();
            settle((Parent) s.getScene().getRoot());
            return s;
        });
        Parent login = (Parent) stage.getScene().getRoot();
        TextField username = (TextField) login.lookup("#usernameField");
        PasswordField password = (PasswordField) login.lookup("#passwordField");
        Label message = (Label) login.lookup("#messageLabel");

        onFx(() -> {
            username.setText("carol");
            password.setText("abc");
            buttonWithText(login, "Sign up").fire();
            settle(login);
            return null;
        });
        assertFalse(message.getText().isBlank(), "short password should show a validation message");
        assertTrue(stage.getScene().getRoot() == login, "still on login after a failed sign-up");

        onFx(() -> {
            password.setText("secret1");
            buttonWithText(login, "Sign up").fire();
            return null;
        });
        Parent main = (Parent) stage.getScene().getRoot();
        assertTrue(main.getStyleClass().contains("main-root"), "signed-up user lands on the main screen");
        assertTrue(services.auth().logIn("carol", "secret1") != null);
    }
}
