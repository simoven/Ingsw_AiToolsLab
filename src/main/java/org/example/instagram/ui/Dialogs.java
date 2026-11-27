package org.example.instagram.ui;

import javafx.scene.control.Alert;

/**
 * Shows unexpected failures to the user.
 */
final class Dialogs {

    private Dialogs() {
    }

    static void error(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
