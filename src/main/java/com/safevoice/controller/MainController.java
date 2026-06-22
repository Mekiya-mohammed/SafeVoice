package com.safevoice.controller;

import com.safevoice.util.AlertHelper;
import com.safevoice.view.SceneNavigator;
import com.safevoice.view.ViewPath;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

import java.io.IOException;

/**
 * Main portal controller — routes users to User or Admin flows.
 */
public class MainController {

    @FXML
    private Button userPortalButton;

    @FXML
    private Button adminPortalButton;

    @FXML
    private void openUserPortal() {
        try {
            SceneNavigator.navigateTo(ViewPath.SUBMIT_REPORT);
        } catch (IOException ex) {
            AlertHelper.showError("Navigation Error", "Unable to open the User Portal.", ex);
        }
    }

    @FXML
    private void openAdminPortal() {
        try {
            SceneNavigator.navigateTo(ViewPath.ADMIN_LOGIN);
        } catch (IOException ex) {
            AlertHelper.showError("Navigation Error", "Unable to open the Admin Portal.", ex);
        }
    }

    @FXML
    private void openTrackReport() {
        try {
            SceneNavigator.navigateTo(ViewPath.TRACK_REPORT);
        } catch (IOException ex) {
            AlertHelper.showError("Navigation Error", "Unable to open Track Report.", ex);
        }
    }
}
