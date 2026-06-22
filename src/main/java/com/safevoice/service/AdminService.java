package com.safevoice.service;

import com.safevoice.exception.DatabaseException;
import com.safevoice.exception.InvalidReportException;
import com.safevoice.model.Admin;
import com.safevoice.repository.AdminDAO;

import java.util.Optional;

/**
 * Business logic for administrator authentication.
 */
public class AdminService {

    private final AdminDAO adminDAO;
    private final ValidationService validationService;
    private final FileHandler fileHandler;

    public AdminService() throws DatabaseException {
        this.adminDAO = new AdminDAO();
        this.validationService = new ValidationService();
        this.fileHandler = new FileHandler();
    }

    public Admin login(String username, String password) throws InvalidReportException, DatabaseException {
        validationService.validateLogin(username, password);

        Optional<Admin> admin = adminDAO.authenticate(username, password);
        if (admin.isEmpty()) {
            fileHandler.logEvent("Failed login attempt for username: " + username);
            throw new InvalidReportException("Invalid username or password.");
        }

        fileHandler.logEvent("Admin logged in: " + username);
        return admin.get();
    }
}
