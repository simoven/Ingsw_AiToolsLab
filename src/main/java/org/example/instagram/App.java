package org.example.instagram;

import javafx.application.Application;
import javafx.stage.Stage;
import org.example.instagram.service.AppServices;
import org.example.instagram.ui.Navigator;

import java.nio.file.Path;

/**
 * JavaFX entry point. Local data (SQLite database and uploaded photos) lives in {@code ./data}.
 */
public class App extends Application {

    private static final Path DATA_DIR = Path.of("data");

    @Override
    public void start(Stage stage) {
        AppServices services = AppServices.create(DATA_DIR);
        Navigator navigator = new Navigator(stage, services);
        navigator.showLogin();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
