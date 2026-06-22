package com.safevoice.controller;

import com.safevoice.util.AlertHelper;
import com.safevoice.view.SceneNavigator;
import com.safevoice.view.ViewPath;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

import java.io.IOException;

/**
 * Controller for the post-submission success screen.
 */
public class SuccessController implements SceneNavigator.DataReceiver {

    @FXML
    private Label reportIdLabel;

    private String reportId;

    @Override
    public void receiveData(Object data) {
        if (data instanceof String id) {
            reportId = id;
            reportIdLabel.setText(id);
        }
    }

    @FXML
    private void copyReportId() {
        if (reportId == null || reportId.isBlank()) {
            return;
        }

        ClipboardContent content = new ClipboardContent();
        content.putString(reportId);
        Clipboard.getSystemClipboard().setContent(content);
        AlertHelper.showInfo("Copied", "Report ID copied to clipboard.");
    }

    @FXML
    private void trackReport() {
        try {
            SceneNavigator.navigateTo(ViewPath.TRACK_REPORT, reportId);
        } catch (IOException ex) {
            AlertHelper.showError("Navigation Error", "Unable to open Track Report.", ex);
        }
    }

    @FXML
    private void goHome() {
        try {
            SceneNavigator.navigateTo(ViewPath.MAIN);
        } catch (IOException ex) {
            AlertHelper.showError("Navigation Error", "Unable to return to main portal.", ex);
        }
    }
}
