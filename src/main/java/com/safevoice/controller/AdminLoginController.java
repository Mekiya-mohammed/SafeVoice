package com.safevoice.controller;

import com.safevoice.exception.DatabaseException;
import com.safevoice.exception.InvalidReportException;
import com.safevoice.model.Admin;
import com.safevoice.service.AdminService;
import com.safevoice.util.AlertHelper;
import com.safevoice.util.ServiceFactory;
import com.safevoice.view.SceneNavigator;
import com.safevoice.view.ViewPath;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

/**
 * Controller for administrator authentication.
 */
public class AdminLoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    private AdminService adminService;

    @FXML
    private void initialize() {
        try {
            adminService = ServiceFactory.getAdminService();
        } catch (DatabaseException ex) {
            AlertHelper.showError("Database Error", "Unable to connect to the database.", ex);
        }
    }

    @FXML
    private void login() {
        if (adminService == null) {
            AlertHelper.showError("Database Error", "Authentication service is unavailable.");
            return;
        }

        try {
            Admin admin = adminService.login(usernameField.getText(), passwordField.getText());
            SceneNavigator.navigateTo(ViewPath.ADMIN_DASHBOARD, admin);
        } catch (InvalidReportException ex) {
            AlertHelper.showWarning("Login Failed", ex.getMessage());
        } catch (DatabaseException ex) {
            AlertHelper.showError("Database Error", "Authentication failed.", ex);
        } catch (IOException ex) {
            AlertHelper.showError("Navigation Error", "Unable to open admin dashboard.", ex);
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
}
