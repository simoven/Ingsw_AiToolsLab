package org.example.instagram.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.instagram.model.User;
import org.example.instagram.service.AppServices;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.Consumer;

/**
 * Switches between screens. Each FXML view is loaded, then its controller is handed the services it needs.
 */
public final class Navigator {

    private final Stage stage;
    private final AppServices services;

    public Navigator(Stage stage, AppServices services) {
        this.stage = stage;
        this.services = services;
    }

    public void showLogin() {
        Parent root = loadView("login-view.fxml", (LoginController c) -> c.init(this, services));
        show(root, 420, 540, "Instagram Clone - Log in");
    }

    public void showMain(User user) {
        Parent root = loadView("main-view.fxml", (MainController c) -> c.init(this, services, user));
        show(root, 960, 720, "Instagram Clone");
    }

    /**
     * Loads an FXML view from this package and lets {@code init} configure its controller.
     */
    public <C> Parent loadView(String fxmlName, Consumer<C> init) {
        FXMLLoader loader = new FXMLLoader(Navigator.class.getResource(fxmlName));
        try {
            Parent root = loader.load();
            C controller = loader.getController();
            init.accept(controller);
            return root;
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot load view " + fxmlName, e);
        }
    }

    private void show(Parent root, double width, double height, String title) {
        Scene scene = new Scene(root, width, height);
        scene.getStylesheets().add(Navigator.class.getResource("style.css").toExternalForm());
        stage.setTitle(title);
        stage.setScene(scene);
    }
}
