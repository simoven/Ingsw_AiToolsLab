package org.example.instagram.ui;

import javafx.fxml.FXML;
import javafx.scene.layout.VBox;
import org.example.instagram.config.DataAccessException;
import org.example.instagram.model.User;
import org.example.instagram.service.AppServices;

/**
 * Lists every other user so the viewer can follow or unfollow them.
 */
public class ExploreController {

    @FXML
    private VBox usersBox;

    private AppServices services;
    private User user;

    void init(AppServices services, User user) {
        this.services = services;
        this.user = user;
        refresh();
    }

    private void refresh() {
        try {
            usersBox.getChildren().setAll(services.users().discover(user.username()).stream()
                    .map(summary -> UserRow.create(summary, follow -> toggleFollow(summary.username(), follow)))
                    .toList());
        } catch (DataAccessException e) {
            Dialogs.error(e.getMessage());
        }
    }

    private void toggleFollow(String target, boolean follow) {
        try {
            if (follow) {
                services.users().follow(user.username(), target);
            } else {
                services.users().unfollow(user.username(), target);
            }
        } catch (DataAccessException | IllegalArgumentException e) {
            Dialogs.error(e.getMessage());
        }
        refresh();
    }
}
