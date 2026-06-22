package com.safevoice.repository;

import com.safevoice.exception.DatabaseException;
import com.safevoice.model.Report;
import com.safevoice.model.ReportCategory;
import com.safevoice.model.ReportPriority;
import com.safevoice.model.ReportStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data access object for the reports table.
 */
public class ReportDAO {

    private final DatabaseConnection databaseConnection;

    public ReportDAO() throws DatabaseException {
        this.databaseConnection = DatabaseConnection.getInstance();
    }

    public String generateNextReportId() throws DatabaseException {
        String sql = "SELECT report_id FROM reports ORDER BY report_id DESC LIMIT 1";

        try (Connection connection = databaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            if (resultSet.next()) {
                String lastId = resultSet.getString("report_id");
                int numericPart = Integer.parseInt(lastId.substring(1));
                return "R%03d".formatted(numericPart + 1);
            }
            return "R001";
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to generate report ID.", ex);
        }
    }

    public void insert(Report report) throws DatabaseException {
        String sql = """
                INSERT INTO reports (report_id, title, description, category, priority, status, evidence_file, date_created)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, report.getReportId());
            statement.setString(2, report.getTitle());
            statement.setString(3, report.getDescription());
            statement.setString(4, report.getCategory().getDisplayName());
            statement.setString(5, report.getPriority().getDisplayName());
            statement.setString(6, report.getStatus().getDisplayName());
            statement.setString(7, report.getEvidenceFile());
            statement.setTimestamp(8, Timestamp.valueOf(report.getDateCreated()));

            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to insert report.", ex);
        }
    }

    public Optional<Report> findById(String reportId) throws DatabaseException {
        String sql = "SELECT * FROM reports WHERE report_id = ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, reportId.trim().toUpperCase());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to find report by ID.", ex);
        }
    }

    public List<Report> findAll() throws DatabaseException {
        String sql = "SELECT * FROM reports ORDER BY date_created DESC";
        List<Report> reports = new ArrayList<>();

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                reports.add(mapRow(resultSet));
            }
            return reports;
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to retrieve reports.", ex);
        }
    }

    public List<Report> findByStatus(ReportStatus status) throws DatabaseException {
        String sql = "SELECT * FROM reports WHERE status = ? ORDER BY date_created DESC";
        List<Report> reports = new ArrayList<>();

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status.getDisplayName());

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    reports.add(mapRow(resultSet));
                }
            }
            return reports;
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to fetch reports by status.", ex);
        }
    }

    public void updateStatus(String reportId, ReportStatus status, String adminNotes) throws DatabaseException {
        String sql = "UPDATE reports SET status = ?, admin_notes = ? WHERE report_id = ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status.getDisplayName());
            statement.setString(2, adminNotes);
            statement.setString(3, reportId);

            int rowsUpdated = statement.executeUpdate();
            if (rowsUpdated == 0) {
                throw new DatabaseException("Report not found: " + reportId);
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to update report status.", ex);
        }
    }

    private Report mapRow(ResultSet resultSet) throws SQLException {
        Report report = new Report();
        report.setReportId(resultSet.getString("report_id"));
        report.setTitle(resultSet.getString("title"));
        report.setDescription(resultSet.getString("description"));
        report.setCategory(ReportCategory.fromDisplayName(resultSet.getString("category")));
        report.setPriority(ReportPriority.fromDisplayName(resultSet.getString("priority")));
        report.setStatus(ReportStatus.fromDisplayName(resultSet.getString("status")));
        report.setEvidenceFile(resultSet.getString("evidence_file"));
        report.setAdminNotes(resultSet.getString("admin_notes"));

        Timestamp timestamp = resultSet.getTimestamp("date_created");
        if (timestamp != null) {
            report.setDateCreated(timestamp.toLocalDateTime());
        } else {
            report.setDateCreated(LocalDateTime.now());
        }
        return report;
    }
}
