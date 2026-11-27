package org.example.instagram.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.FlowPane;
import org.example.instagram.config.DataAccessException;
import org.example.instagram.model.Post;
import org.example.instagram.model.User;
import org.example.instagram.service.AppServices;

import java.util.List;

/**
 * Profile of the logged-in user: their posts, followers and following.
 */
public class ProfileController {

    @FXML
    private Label usernameLabel;
    @FXML
    private Label postCountLabel;
    @FXML
    private Label followerCountLabel;
    @FXML
    private Label followingCountLabel;
    @FXML
    private FlowPane postsPane;
    @FXML
    private ListView<String> followersList;
    @FXML
    private ListView<String> followingList;

    void init(AppServices services, User user) {
        usernameLabel.setText(user.username());
        try {
            List<Post> posts = services.posts().postsBy(user.username(), user.username());
            List<String> followers = services.users().followersOf(user.username());
            List<String> following = services.users().followingOf(user.username());

            postCountLabel.setText(String.valueOf(posts.size()));
            followerCountLabel.setText(String.valueOf(followers.size()));
            followingCountLabel.setText(String.valueOf(following.size()));

            postsPane.getChildren().setAll(posts.stream()
                    .map(post -> PostCard.thumbnail(services.posts().imagePath(post)))
                    .toList());
            followersList.getItems().setAll(followers);
            followingList.getItems().setAll(following);
        } catch (DataAccessException e) {
            Dialogs.error(e.getMessage());
        }
    }
}
