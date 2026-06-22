package com.safevoice.controller;

import com.safevoice.exception.DatabaseException;
import com.safevoice.model.Admin;
import com.safevoice.model.Report;
import com.safevoice.model.ReportCategory;
import com.safevoice.model.ReportPriority;
import com.safevoice.model.ReportStatus;
import com.safevoice.service.LogService;
import com.safevoice.service.ReportService;
import com.safevoice.util.AlertHelper;
import com.safevoice.util.ServiceFactory;
import com.safevoice.view.SceneNavigator;
import com.safevoice.view.ViewPath;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller for the admin report management dashboard.
 */
public class AdminDashboardController implements SceneNavigator.DataReceiver {

    private static final DateTimeFormatter TABLE_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML
    private Label welcomeLabel;

    @FXML
    private Label activeCountLabel;

    @FXML
    private TableView<Report> reportsTable;

    @FXML
    private TableColumn<Report, String> idColumn;

    @FXML
    private TableColumn<Report, String> titleColumn;

    @FXML
    private TableColumn<Report, String> categoryColumn;

    @FXML
    private TableColumn<Report, String> priorityColumn;

    @FXML
    private TableColumn<Report, String> statusColumn;

    @FXML
    private TableColumn<Report, String> dateColumn;

    @FXML
    private ComboBox<String> categoryFilter;

    @FXML
    private ComboBox<String> priorityFilter;

    @FXML
    private ComboBox<String> statusFilter;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> statusUpdateCombo;

    @FXML
    private TextArea adminNotesArea;

    @FXML
    private TextField logSearchField;

    @FXML
    private ListView<String> auditLogList;

    private ReportService reportService;
    private LogService logService;
    private List<Report> allReports = new ArrayList<>();
    private final ObservableList<Report> filteredReports = FXCollections.observableArrayList();
    private final ObservableList<String> auditLogs = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        try {
            reportService = ServiceFactory.getReportService();
            logService = ServiceFactory.getLogService();
        } catch (DatabaseException ex) {
            AlertHelper.showError("Database Error", "Unable to connect to the database.", ex);
        }

        auditLogList.setItems(auditLogs);
        setupTableColumns();
        setupFilters();
        loadReports();
        refreshAuditLogs();
    }

    @Override
    public void receiveData(Object data) {
        if (data instanceof Admin admin) {
            welcomeLabel.setText("Welcome, " + admin.getUsername());
        }
    }

    @FXML
    private void applyFilters() {
        refreshTable();
    }

    @FXML
    private void refreshAuditLogs() {
        if (logService == null) {
            return;
        }

        String keyword = logSearchField != null ? logSearchField.getText() : "";
        auditLogs.setAll(logService.filterLogs(keyword));
    }

    @FXML
    private void updateSelectedReport() {
        Report selected = reportsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("No Selection", "Please select a report to update.");
            return;
        }
        if (reportService == null) {
            AlertHelper.showError("Database Error", "Report service is unavailable.");
            return;
        }

        String statusValue = statusUpdateCombo.getValue();
        if (statusValue == null || statusValue.isBlank()) {
            AlertHelper.showWarning("Validation Error", "Please select a new status.");
            return;
        }

        try {
            ReportStatus newStatus = ReportStatus.fromDisplayName(statusValue);
            reportService.updateReportStatus(
                    selected.getReportId(),
                    newStatus,
                    adminNotesArea.getText().trim()
            );
            loadReports();
            refreshAuditLogs();
            AlertHelper.showInfo("Updated", "Report " + selected.getReportId() + " updated successfully.");
        } catch (DatabaseException ex) {
            AlertHelper.showError("Database Error", "Failed to update report.", ex);
        }
    }

    @FXML
    private void logout() {
        try {
            SceneNavigator.navigateTo(ViewPath.MAIN);
        } catch (IOException ex) {
            AlertHelper.showError("Navigation Error", "Unable to return to main portal.", ex);
        }
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getReportId()));
        titleColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTitle()));
        categoryColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCategory().getDisplayName()));
        priorityColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPriority().getDisplayName()));
        statusColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus().getDisplayName()));
        dateColumn.setCellValueFactory(data -> {
            Report report = data.getValue();
            String formatted = report.getDateCreated() != null
                    ? report.getDateCreated().format(TABLE_DATE_FORMAT)
                    : "";
            return new SimpleStringProperty(formatted);
        });

        reportsTable.setItems(filteredReports);
        reportsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                statusUpdateCombo.setValue(newVal.getStatus().getDisplayName());
                adminNotesArea.setText(newVal.getAdminNotes() != null ? newVal.getAdminNotes() : "");
            }
        });
    }

    private void setupFilters() {
        categoryFilter.getItems().addAll("All",
                ReportCategory.BULLYING.getDisplayName(),
                ReportCategory.HARASSMENT.getDisplayName(),
                ReportCategory.CHEATING.getDisplayName(),
                ReportCategory.FACILITY_ISSUE.getDisplayName());
        categoryFilter.setValue("All");

        priorityFilter.getItems().addAll("All",
                ReportPriority.LOW.getDisplayName(),
                ReportPriority.MEDIUM.getDisplayName(),
                ReportPriority.HIGH.getDisplayName(),
                ReportPriority.CRITICAL.getDisplayName());
        priorityFilter.setValue("All");

        statusFilter.getItems().addAll("All",
                ReportStatus.PENDING.getDisplayName(),
                ReportStatus.IN_PROGRESS.getDisplayName(),
                ReportStatus.RESOLVED.getDisplayName());
        statusFilter.setValue("All");

        statusUpdateCombo.getItems().addAll(
                ReportStatus.PENDING.getDisplayName(),
                ReportStatus.IN_PROGRESS.getDisplayName(),
                ReportStatus.RESOLVED.getDisplayName()
        );
    }

    private void loadReports() {
        if (reportService == null) {
            return;
        }

        try {
            allReports = reportService.getAllReports();
            activeCountLabel.setText("Active cases: " + reportService.getActiveReports().size());
            refreshTable();
        } catch (DatabaseException ex) {
            AlertHelper.showError("Database Error", "Failed to load reports.", ex);
        }
    }

    private void refreshTable() {
        if (reportService == null) {
            return;
        }

        List<Report> results = reportService.filterReports(
                allReports,
                categoryFilter.getValue(),
                priorityFilter.getValue(),
                statusFilter.getValue(),
                searchField.getText()
        );

        filteredReports.setAll(results);
    }
}
