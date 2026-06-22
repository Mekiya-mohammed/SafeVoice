package com.safevoice;

import com.safevoice.exception.DatabaseException;
import com.safevoice.util.AlertHelper;
import com.safevoice.util.DatabaseInitializer;
import com.safevoice.view.SceneNavigator;
import com.safevoice.view.ViewPath;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

/**
 * Entry point for the SafeVoice desktop application.
 */
public class SafeVoiceApp extends Application {

    private static final int WINDOW_WIDTH = 960;
    private static final int WINDOW_HEIGHT = 640;

    @Override
    public void start(Stage primaryStage) {
        try {
            DatabaseInitializer.initializeIfNeeded();
        } catch (DatabaseException ex) {
            AlertHelper.showError(
                    "Database Connection Failed",
                    ex.getMessage() + System.lineSeparator() + System.lineSeparator()
                            + "Update src/main/resources/application.properties and ensure MySQL is running."
            );
            Platform.exit();
            return;
        }

        try {
            SceneNavigator.init(primaryStage);
            SceneNavigator.navigateTo(ViewPath.MAIN);

            primaryStage.setMinWidth(800);
            primaryStage.setMinHeight(560);
            primaryStage.setWidth(WINDOW_WIDTH);
            primaryStage.setHeight(WINDOW_HEIGHT);
            primaryStage.setTitle("SafeVoice - Anonymous Campus Reporting");
            primaryStage.show();
        } catch (Exception ex) {
            AlertHelper.showError("Startup Error", "The application failed to start.", ex);
            Platform.exit();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
