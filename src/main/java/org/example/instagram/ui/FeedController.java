package org.example.instagram.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.example.instagram.config.DataAccessException;
import org.example.instagram.model.Post;
import org.example.instagram.model.User;
import org.example.instagram.service.AppServices;

import java.util.List;

/**
 * Feed of photos from the users the viewer follows, with like toggles.
 */
public class FeedController {

    @FXML
    private VBox postsBox;
    @FXML
    private Label emptyLabel;

    private AppServices services;
    private User user;

    void init(AppServices services, User user) {
        this.services = services;
        this.user = user;
        refresh();
    }

    private void refresh() {
        List<Post> feed;
        try {
            feed = services.posts().feedFor(user.username());
        } catch (DataAccessException e) {
            Dialogs.error(e.getMessage());
            return;
        }
        emptyLabel.setVisible(feed.isEmpty());
        emptyLabel.setManaged(feed.isEmpty());
        postsBox.getChildren().setAll(feed.stream()
                .map(post -> PostCard.feedCard(
                        post,
                        services.posts().imagePath(post),
                        liked -> toggleLike(post, liked)))
                .toList());
    }

    private void toggleLike(Post post, boolean liked) {
        try {
            services.posts().setLiked(post.id(), user.username(), liked);
        } catch (DataAccessException e) {
            Dialogs.error(e.getMessage());
        }
        refresh();
    }
}
