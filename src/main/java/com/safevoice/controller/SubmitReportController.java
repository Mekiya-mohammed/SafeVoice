package com.safevoice.controller;

import com.safevoice.exception.DatabaseException;
import com.safevoice.exception.InvalidReportException;
import com.safevoice.model.Report;
import com.safevoice.model.ReportCategory;
import com.safevoice.model.ReportPriority;
import com.safevoice.service.ReportService;
import com.safevoice.util.AlertHelper;
import com.safevoice.util.ServiceFactory;
import com.safevoice.view.SceneNavigator;
import com.safevoice.view.ViewPath;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;

/**
 * Controller for the anonymous report submission form.
 */
public class SubmitReportController {

    @FXML
    private ComboBox<String> categoryComboBox;

    @FXML
    private TextField titleField;

    @FXML
    private TextArea descriptionArea;

    @FXML
    private RadioButton lowPriorityRadio;

    @FXML
    private RadioButton mediumPriorityRadio;

    @FXML
    private RadioButton highPriorityRadio;

    @FXML
    private RadioButton criticalPriorityRadio;

    @FXML
    private Label evidenceLabel;

    private ToggleGroup priorityGroup;
    private File selectedEvidence;
    private ReportService reportService;

    @FXML
    private void initialize() {
        try {
            reportService = ServiceFactory.getReportService();
        } catch (DatabaseException ex) {
            AlertHelper.showError("Database Error", "Unable to connect to the database.", ex);
        }

        categoryComboBox.getItems().addAll(
                ReportCategory.BULLYING.getDisplayName(),
                ReportCategory.HARASSMENT.getDisplayName(),
                ReportCategory.CHEATING.getDisplayName(),
                ReportCategory.FACILITY_ISSUE.getDisplayName()
        );

        priorityGroup = new ToggleGroup();
        lowPriorityRadio.setToggleGroup(priorityGroup);
        mediumPriorityRadio.setToggleGroup(priorityGroup);
        highPriorityRadio.setToggleGroup(priorityGroup);
        criticalPriorityRadio.setToggleGroup(priorityGroup);
        mediumPriorityRadio.setSelected(true);
    }

    @FXML
    private void attachEvidence() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Evidence File");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("All Files", "*.*"),
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"),
                new FileChooser.ExtensionFilter("Documents", "*.pdf", "*.doc", "*.docx", "*.txt")
        );

        File file = fileChooser.showOpenDialog(titleField.getScene().getWindow());
        if (file != null) {
            selectedEvidence = file;
            evidenceLabel.setText("Attached: " + file.getName());
        }
    }

    @FXML
    private void submitReport() {
        if (reportService == null) {
            AlertHelper.showError("Database Error", "Report service is unavailable.");
            return;
        }

        try {
            if (categoryComboBox.getValue() == null) {
                throw new InvalidReportException("Please select a category.");
            }

            ReportCategory category = ReportCategory.fromDisplayName(categoryComboBox.getValue());
            ReportPriority priority = resolveSelectedPriority();

            Report report = reportService.submitReport(
                    titleField.getText(),
                    descriptionArea.getText(),
                    category,
                    priority,
                    selectedEvidence
            );

            SceneNavigator.navigateTo(ViewPath.SUCCESS, report.getReportId());
        } catch (InvalidReportException ex) {
            AlertHelper.showWarning("Validation Error", ex.getMessage());
        } catch (DatabaseException ex) {
            AlertHelper.showError("Database Error", "Failed to submit report.", ex);
        } catch (IOException ex) {
            AlertHelper.showError("Navigation Error", "Unable to open success screen.", ex);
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

    @FXML
    private void openTrackReport() {
        try {
            SceneNavigator.navigateTo(ViewPath.TRACK_REPORT);
        } catch (IOException ex) {
            AlertHelper.showError("Navigation Error", "Unable to open Track Report.", ex);
        }
    }

    private ReportPriority resolveSelectedPriority() throws InvalidReportException {
        RadioButton selected = (RadioButton) priorityGroup.getSelectedToggle();
        if (selected == null) {
            throw new InvalidReportException("Please select a priority level.");
        }
        return ReportPriority.fromDisplayName(selected.getText());
    }
}
