package com.safevoice.controller;

import com.safevoice.exception.DatabaseException;
import com.safevoice.exception.InvalidReportException;
import com.safevoice.model.Report;
import com.safevoice.service.ReportService;
import com.safevoice.util.AlertHelper;
import com.safevoice.util.ServiceFactory;
import com.safevoice.view.SceneNavigator;
import com.safevoice.view.ViewPath;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.time.format.DateTimeFormatter;

/**
 * Controller for tracking report status by ID.
 */
public class TrackReportController implements SceneNavigator.DataReceiver {

    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");

    @FXML
    private TextField reportIdField;

    @FXML
    private VBox resultPanel;

    @FXML
    private Label statusLabel;

    @FXML
    private Label categoryLabel;

    @FXML
    private Label priorityLabel;

    @FXML
    private Label titleLabel;

    @FXML
    private Label dateLabel;

    @FXML
    private Label notesLabel;

    private ReportService reportService;

    @FXML
    private void initialize() {
        try {
            reportService = ServiceFactory.getReportService();
        } catch (DatabaseException ex) {
            AlertHelper.showError("Database Error", "Unable to connect to the database.", ex);
        }
        resultPanel.setVisible(false);
        resultPanel.setManaged(false);
    }

    @Override
    public void receiveData(Object data) {
        if (data instanceof String reportId) {
            reportIdField.setText(reportId);
            searchReport();
        }
    }

    @FXML
    private void searchReport() {
        if (reportService == null) {
            AlertHelper.showError("Database Error", "Report service is unavailable.");
            return;
        }

        try {
            Report report = reportService.trackReport(reportIdField.getText());
            displayReport(report);
        } catch (InvalidReportException ex) {
            hideResult();
            AlertHelper.showWarning("Not Found", ex.getMessage());
        } catch (DatabaseException ex) {
            hideResult();
            AlertHelper.showError("Database Error", "Failed to retrieve report.", ex);
        }
    }

    @FXML
    private void goBack() {
        try {
            SceneNavigator.navigateTo(ViewPath.MAIN);
        } catch (IOException ex) {
            AlertHelper.showError("Navigation Error", "Unable to return to main portal.", ex);
        }
    }

    private void displayReport(Report report) {
        statusLabel.setText(report.getStatus().getDisplayName());
        categoryLabel.setText(report.getCategory().getDisplayName());
        priorityLabel.setText(report.getPriority().getDisplayName());
        titleLabel.setText(report.getTitle());
        dateLabel.setText(report.getDateCreated() != null
                ? report.getDateCreated().format(DISPLAY_FORMAT)
                : "N/A");

        String notes = report.getAdminNotes();
        notesLabel.setText(notes == null || notes.isBlank() ? "No admin response yet." : notes);

        resultPanel.setVisible(true);
        resultPanel.setManaged(true);
    }

    private void hideResult() {
        resultPanel.setVisible(false);
        resultPanel.setManaged(false);
    }
}
