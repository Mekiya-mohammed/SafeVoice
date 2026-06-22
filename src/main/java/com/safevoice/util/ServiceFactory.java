package com.safevoice.util;

import com.safevoice.exception.DatabaseException;
import com.safevoice.service.AdminService;
import com.safevoice.service.LogService;
import com.safevoice.service.ReportService;

/**
 * Provides shared service instances across controllers to keep JDBC and file I/O consistent.
 */
public final class ServiceFactory {

    private static ReportService reportService;
    private static AdminService adminService;
    private static LogService logService;

    private ServiceFactory() {
    }

    public static synchronized ReportService getReportService() throws DatabaseException {
        if (reportService == null) {
            reportService = new ReportService();
        }
        return reportService;
    }

    public static synchronized AdminService getAdminService() throws DatabaseException {
        if (adminService == null) {
            adminService = new AdminService();
        }
        return adminService;
    }

    public static synchronized LogService getLogService() {
        if (logService == null) {
            logService = new LogService();
        }
        return logService;
    }
}
