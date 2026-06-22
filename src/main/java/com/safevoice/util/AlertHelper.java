package com.safevoice.util;

import javafx.scene.control.Alert;

/**
 * Centralized JavaFX alert dialogs for consistent user-facing error handling.
 */
public final class AlertHelper {

    private AlertHelper() {
    }

    public static void showError(String title, String message) {
        showError(title, message, null);
    }

    public static void showError(String title, String message, Exception exception) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        if (exception != null && exception.getMessage() != null) {
            alert.setContentText(message + System.lineSeparator() + exception.getMessage());
        } else {
            alert.setContentText(message);
        }
        alert.showAndWait();
    }

    public static void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
