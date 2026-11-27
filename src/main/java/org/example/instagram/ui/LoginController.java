package org.example.instagram.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.example.instagram.config.DataAccessException;
import org.example.instagram.model.User;
import org.example.instagram.service.AppServices;

import java.util.function.Supplier;

public class LoginController {

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label messageLabel;

    private Navigator navigator;
    private AppServices services;

    void init(Navigator navigator, AppServices services) {
        this.navigator = navigator;
        this.services = services;
    }

    @FXML
    private void onLogin() {
        attempt(() -> services.auth().logIn(usernameField.getText(), passwordField.getText()));
    }

    @FXML
    private void onSignUp() {
        attempt(() -> services.auth().signUp(usernameField.getText(), passwordField.getText()));
    }

    private void attempt(Supplier<User> action) {
        messageLabel.setText("");
        User user;
        try {
            user = action.get();
        } catch (IllegalArgumentException | DataAccessException e) {
            messageLabel.setText(e.getMessage());
            return;
        }
        navigator.showMain(user);
    }
}
