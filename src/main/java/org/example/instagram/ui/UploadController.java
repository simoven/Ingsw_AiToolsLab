package org.example.instagram.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import org.example.instagram.config.DataAccessException;
import org.example.instagram.model.User;
import org.example.instagram.service.AppServices;

import java.io.File;
import java.nio.file.Path;

/**
 * Lets the user pick a photo from disk and publish it as a new post.
 */
public class UploadController {

    @FXML
    private Button chooseButton;
    @FXML
    private ImageView previewView;
    @FXML
    private Label fileLabel;
    @FXML
    private Button publishButton;
    @FXML
    private Label statusLabel;

    private AppServices services;
    private User user;
    private Runnable onPublished;
    private Path selectedFile;

    void init(AppServices services, User user, Runnable onPublished) {
        this.services = services;
        this.user = user;
        this.onPublished = onPublished;
        publishButton.setDisable(true);
    }

    @FXML
    private void onChoose() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose a photo");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "Images", "*.jpg", "*.jpeg", "*.png", "*.gif", "*.bmp"));
        File file = chooser.showOpenDialog(chooseButton.getScene().getWindow());
        if (file == null) {
            return;
        }
        selectedFile = file.toPath();
        previewView.setImage(new Image(selectedFile.toUri().toString()));
        fileLabel.setText(file.getName());
        publishButton.setDisable(false);
        statusLabel.setText("");
    }

    @FXML
    private void onPublish() {
        if (selectedFile == null) {
            return;
        }
        try {
            services.posts().createPost(user.username(), selectedFile);
        } catch (IllegalArgumentException | DataAccessException e) {
            statusLabel.setText(e.getMessage());
            return;
        }
        selectedFile = null;
        previewView.setImage(null);
        fileLabel.setText("No file selected");
        publishButton.setDisable(true);
        onPublished.run();
    }
}
