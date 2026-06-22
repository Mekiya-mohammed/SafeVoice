package com.safevoice.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Domain model representing an anonymous campus report.
 */
public class Report {

    private String reportId;
    private String title;
    private String description;
    private ReportCategory category;
    private ReportPriority priority;
    private ReportStatus status;
    private String evidenceFile;
    private String adminNotes;
    private LocalDateTime dateCreated;

    public Report() {
        this.status = ReportStatus.PENDING;
    }

    public Report(String reportId, String title, String description,
                  ReportCategory category, ReportPriority priority) {
        this();
        this.reportId = reportId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.dateCreated = LocalDateTime.now();
    }

    public String getReportId() {
        return reportId;
    }

    public void setReportId(String reportId) {
        this.reportId = reportId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ReportCategory getCategory() {
        return category;
    }

    public void setCategory(ReportCategory category) {
        this.category = category;
    }

    public ReportPriority getPriority() {
        return priority;
    }

    public void setPriority(ReportPriority priority) {
        this.priority = priority;
    }

    public ReportStatus getStatus() {
        return status;
    }

    public void setStatus(ReportStatus status) {
        this.status = status;
    }

    public String getEvidenceFile() {
        return evidenceFile;
    }

    public void setEvidenceFile(String evidenceFile) {
        this.evidenceFile = evidenceFile;
    }

    public String getAdminNotes() {
        return adminNotes;
    }

    public void setAdminNotes(String adminNotes) {
        this.adminNotes = adminNotes;
    }

    public LocalDateTime getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(LocalDateTime dateCreated) {
        this.dateCreated = dateCreated;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Report report)) {
            return false;
        }
        return Objects.equals(reportId, report.reportId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reportId);
    }

    @Override
    public String toString() {
        return "Report{reportId='%s', title='%s', status=%s}".formatted(reportId, title, status);
    }
}
