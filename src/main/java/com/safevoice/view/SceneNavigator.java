package com.safevoice.view;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

/**
 * Central navigation helper for switching JavaFX scenes with global stylesheet binding.
 */
public final class SceneNavigator {

    private static final String STYLESHEET = "/css/styles.css";
    private static Stage primaryStage;

    private SceneNavigator() {
    }

    public static void init(Stage stage) {
        primaryStage = stage;
    }

    public static void navigateTo(ViewPath viewPath) throws IOException {
        navigateTo(viewPath, null);
    }

    public static void navigateTo(ViewPath viewPath, Object controllerData) throws IOException {
        FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(
                SceneNavigator.class.getResource(viewPath.getFxmlPath()),
                "FXML not found: " + viewPath.getFxmlPath()
        ));

        Parent root = loader.load();
        applyStylesheet(root);

        if (controllerData != null) {
            Object controller = loader.getController();
            if (controller instanceof DataReceiver receiver) {
                receiver.receiveData(controllerData);
            }
        }

        Scene scene = primaryStage.getScene();
        if (scene == null) {
            scene = new Scene(root);
            primaryStage.setScene(scene);
        } else {
            scene.setRoot(root);
        }

        applyStylesheet(scene.getRoot());
        ensureStylesheetOnScene(scene);

        primaryStage.setTitle(viewPath.getTitle());
    }

    private static void applyStylesheet(Parent root) {
        if (root == null) {
            return;
        }
        if (!root.getStylesheets().contains(getStylesheetUrl())) {
            root.getStylesheets().add(getStylesheetUrl());
        }
    }

    private static void ensureStylesheetOnScene(Scene scene) {
        if (!scene.getStylesheets().contains(getStylesheetUrl())) {
            scene.getStylesheets().add(getStylesheetUrl());
        }
    }

    private static String getStylesheetUrl() {
        return Objects.requireNonNull(
                SceneNavigator.class.getResource(STYLESHEET),
                "Stylesheet not found: " + STYLESHEET
        ).toExternalForm();
    }

    public interface DataReceiver {
        void receiveData(Object data);
    }
}
