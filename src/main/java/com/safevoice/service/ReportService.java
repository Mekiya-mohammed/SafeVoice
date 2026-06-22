package com.safevoice.service;

import com.safevoice.exception.DatabaseException;
import com.safevoice.exception.InvalidReportException;
import com.safevoice.model.Report;
import com.safevoice.model.ReportCategory;
import com.safevoice.model.ReportPriority;
import com.safevoice.model.ReportStatus;
import com.safevoice.repository.ReportDAO;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Business logic for report lifecycle management.
 */
public class ReportService {

    private final ReportDAO reportDAO;
    private final ValidationService validationService;
    private final FileHandler fileHandler;

    public ReportService() throws DatabaseException {
        this.reportDAO = new ReportDAO();
        this.validationService = new ValidationService();
        this.fileHandler = new FileHandler();
    }

    public Report submitReport(String title, String description, ReportCategory category,
                               ReportPriority priority, File evidenceFile)
            throws InvalidReportException, DatabaseException {

        Report report = new Report();
        report.setTitle(title.trim());
        report.setDescription(description.trim());
        report.setCategory(category);
        report.setPriority(priority);
        report.setStatus(ReportStatus.PENDING);
        report.setDateCreated(LocalDateTime.now());

        validationService.validateReport(report);

        if (evidenceFile != null) {
            try {
                report.setEvidenceFile(fileHandler.saveEvidence(evidenceFile));
            } catch (IOException ex) {
                throw new DatabaseException("Failed to save evidence file.", ex);
            }
        }

        report.setReportId(reportDAO.generateNextReportId());
        reportDAO.insert(report);

        fileHandler.logEvent("Report submitted: " + report.getReportId() + " | " + report.getTitle());
        return report;
    }

    public Report trackReport(String reportId) throws InvalidReportException, DatabaseException {
        validationService.validateReportId(reportId);
        return reportDAO.findById(reportId)
                .orElseThrow(() -> new InvalidReportException("No report found with ID: " + reportId.trim().toUpperCase()));
    }

    public List<Report> getAllReports() throws DatabaseException {
        return reportDAO.findAll();
    }

    public List<Report> getActiveReports() throws DatabaseException {
        return reportDAO.findAll().stream()
                .filter(report -> report.getStatus() != ReportStatus.RESOLVED)
                .sorted(Comparator.comparing(Report::getDateCreated, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    public List<Report> filterReports(List<Report> reports, String categoryFilter,
                                      String priorityFilter, String statusFilter, String searchId) {
        Stream<Report> stream = reports.stream();

        if (categoryFilter != null && !"All".equalsIgnoreCase(categoryFilter)) {
            stream = stream.filter(report -> report.getCategory().getDisplayName().equalsIgnoreCase(categoryFilter));
        }
        if (priorityFilter != null && !"All".equalsIgnoreCase(priorityFilter)) {
            stream = stream.filter(report -> report.getPriority().getDisplayName().equalsIgnoreCase(priorityFilter));
        }
        if (statusFilter != null && !"All".equalsIgnoreCase(statusFilter)) {
            stream = stream.filter(report -> report.getStatus().getDisplayName().equalsIgnoreCase(statusFilter));
        }
        if (searchId != null && !searchId.trim().isEmpty()) {
            String normalized = searchId.trim().toUpperCase();
            stream = stream.filter(report -> report.getReportId().toUpperCase().contains(normalized));
        }

        return stream
                .sorted(Comparator.comparing(Report::getDateCreated, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    public void updateReportStatus(String reportId, ReportStatus newStatus, String adminNotes)
            throws DatabaseException {
        reportDAO.updateStatus(reportId, newStatus, adminNotes);
        fileHandler.logEvent("Status updated: " + reportId + " -> " + newStatus.getDisplayName());
    }

    public Optional<Report> findById(String reportId) throws DatabaseException {
        return reportDAO.findById(reportId);
    }
}
