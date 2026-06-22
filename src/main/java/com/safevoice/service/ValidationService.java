package com.safevoice.service;

import com.safevoice.exception.InvalidReportException;
import com.safevoice.model.Report;
import com.safevoice.model.ReportCategory;
import com.safevoice.model.ReportPriority;

/**
 * Validates user input before persistence.
 */
public class ValidationService {

    private static final int TITLE_MAX_LENGTH = 255;
    private static final int DESCRIPTION_MIN_LENGTH = 10;

    public void validateReport(Report report) throws InvalidReportException {
        if (report == null) {
            throw new InvalidReportException("Report data is missing.");
        }
        if (isBlank(report.getTitle())) {
            throw new InvalidReportException("Title is required.");
        }
        if (report.getTitle().length() > TITLE_MAX_LENGTH) {
            throw new InvalidReportException("Title must not exceed " + TITLE_MAX_LENGTH + " characters.");
        }
        if (isBlank(report.getDescription())) {
            throw new InvalidReportException("Description is required.");
        }
        if (report.getDescription().trim().length() < DESCRIPTION_MIN_LENGTH) {
            throw new InvalidReportException("Description must be at least " + DESCRIPTION_MIN_LENGTH + " characters.");
        }
        if (report.getCategory() == null) {
            throw new InvalidReportException("Please select a category.");
        }
        if (report.getPriority() == null) {
            throw new InvalidReportException("Please select a priority level.");
        }
    }

    public void validateReportId(String reportId) throws InvalidReportException {
        if (isBlank(reportId)) {
            throw new InvalidReportException("Report ID is required.");
        }
        if (!reportId.trim().matches("(?i)R\\d{3,}")) {
            throw new InvalidReportException("Report ID must follow the format R001.");
        }
    }

    public void validateLogin(String username, String password) throws InvalidReportException {
        if (isBlank(username)) {
            throw new InvalidReportException("Username is required.");
        }
        if (isBlank(password)) {
            throw new InvalidReportException("Password is required.");
        }
    }

    public ReportCategory parseCategory(String value) throws InvalidReportException {
        if (isBlank(value)) {
            throw new InvalidReportException("Please select a category.");
        }
        try {
            return ReportCategory.fromDisplayName(value);
        } catch (IllegalArgumentException ex) {
            throw new InvalidReportException("Invalid category selected.");
        }
    }

    public ReportPriority parsePriority(String value) throws InvalidReportException {
        if (isBlank(value)) {
            throw new InvalidReportException("Please select a priority level.");
        }
        try {
            return ReportPriority.fromDisplayName(value);
        } catch (IllegalArgumentException ex) {
            throw new InvalidReportException("Invalid priority selected.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
