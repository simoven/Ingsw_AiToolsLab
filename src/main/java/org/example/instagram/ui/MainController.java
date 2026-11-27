package org.example.instagram.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import org.example.instagram.model.User;
import org.example.instagram.service.AppServices;

import java.util.List;
import java.util.function.Consumer;

/**
 * Shell shown after log-in: a navigation bar and the content area that displays the selected screen.
 */
public class MainController {

    private static final String ACTIVE_CLASS = "nav-button-active";

    @FXML
    private StackPane contentArea;
    @FXML
    private Button feedButton;
    @FXML
    private Button exploreButton;
    @FXML
    private Button uploadButton;
    @FXML
    private Button profileButton;

    private Navigator navigator;
    private AppServices services;
    private User user;

    void init(Navigator navigator, AppServices services, User user) {
        this.navigator = navigator;
        this.services = services;
        this.user = user;
        showFeed();
    }

    @FXML
    private void showFeed() {
        show(feedButton, "feed-view.fxml", (FeedController c) -> c.init(services, user));
    }

    @FXML
    private void showExplore() {
        show(exploreButton, "explore-view.fxml", (ExploreController c) -> c.init(services, user));
    }

    @FXML
    private void showUpload() {
        show(uploadButton, "upload-view.fxml",
                (UploadController c) -> c.init(services, user, this::showProfile));
    }

    @FXML
    private void showProfile() {
        show(profileButton, "profile-view.fxml", (ProfileController c) -> c.init(services, user));
    }

    @FXML
    private void onLogout() {
        navigator.showLogin();
    }

    private <C> void show(Button active, String fxmlName, Consumer<C> init) {
        for (Button button : List.of(feedButton, exploreButton, uploadButton, profileButton)) {
            button.getStyleClass().remove(ACTIVE_CLASS);
        }
        active.getStyleClass().add(ACTIVE_CLASS);
        contentArea.getChildren().setAll(navigator.loadView(fxmlName, init));
    }
}
