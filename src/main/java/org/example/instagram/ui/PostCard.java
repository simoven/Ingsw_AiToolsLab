package org.example.instagram.ui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.example.instagram.model.Post;

import java.nio.file.Path;
import java.util.function.Consumer;

/**
 * Builds the visual nodes for a post. Holds no application logic: the caller handles like toggles.
 */
final class PostCard {

    static final double FEED_IMAGE_WIDTH = 470;
    static final double THUMBNAIL_SIZE = 200;

    private PostCard() {
    }

    /**
     * A feed entry: author, photo, and a like button with the total count.
     *
     * @param onLikeToggled receives the new liked state when the button is pressed
     */
    static VBox feedCard(Post post, Path imageFile, Consumer<Boolean> onLikeToggled) {
        Label author = new Label(post.author());
        author.getStyleClass().add("post-author");

        ImageView photo = new ImageView(loadImage(imageFile, FEED_IMAGE_WIDTH, 0));
        photo.setFitWidth(FEED_IMAGE_WIDTH);
        photo.setPreserveRatio(true);
        photo.getStyleClass().add("post-image");

        Button likeButton = new Button(post.likedByViewer() ? "\u2665" : "\u2661");
        likeButton.getStyleClass().add(post.likedByViewer() ? "like-button-active" : "like-button");
        likeButton.setOnAction(e -> onLikeToggled.accept(!post.likedByViewer()));

        Label likeCount = new Label(post.likeCount() + (post.likeCount() == 1 ? " like" : " likes"));
        likeCount.getStyleClass().add("like-count");

        HBox footer = new HBox(10, likeButton, likeCount);
        footer.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(10, author, photo, footer);
        card.getStyleClass().add("card");
        card.setMaxWidth(FEED_IMAGE_WIDTH + 40);
        return card;
    }

    /** Square grid thumbnail used on the profile page. */
    static Node thumbnail(Path imageFile) {
        ImageView view = new ImageView(loadImage(imageFile, THUMBNAIL_SIZE, THUMBNAIL_SIZE));
        view.setFitWidth(THUMBNAIL_SIZE);
        view.setFitHeight(THUMBNAIL_SIZE);
        view.setPreserveRatio(true);
        view.getStyleClass().add("thumbnail");
        return view;
    }

    static Image loadImage(Path file, double width, double height) {
        return new Image(file.toUri().toString(), width, height, true, true, true);
    }
}
