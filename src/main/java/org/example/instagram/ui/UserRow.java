package org.example.instagram.ui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import org.example.instagram.model.UserSummary;

import java.util.function.Consumer;

/**
 * A row in the explore list: username and a follow/unfollow button.
 */
final class UserRow {

    private UserRow() {
    }

    /**
     * @param onFollowToggled receives the new "following" state when the button is pressed
     */
    static Node create(UserSummary user, Consumer<Boolean> onFollowToggled) {
        Label name = new Label(user.username());
        name.getStyleClass().add("user-name");

        Button followButton = new Button(user.followedByViewer() ? "Following" : "Follow");
        followButton.getStyleClass().add(user.followedByViewer() ? "button-secondary" : "button-primary");
        followButton.setOnAction(e -> onFollowToggled.accept(!user.followedByViewer()));

        HBox row = new HBox(12, name, new Region(), followButton);
        HBox.setHgrow(row.getChildren().get(1), Priority.ALWAYS);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("card");
        row.getStyleClass().add("user-row");
        return row;
    }
}
