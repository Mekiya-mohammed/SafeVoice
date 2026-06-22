package com.safevoice.view;

/**
 * Registry of FXML view paths and window titles.
 */
public enum ViewPath {
    MAIN("/fxml/main.fxml", "SafeVoice - Anonymous Campus Reporting"),
    SUBMIT_REPORT("/fxml/submit_report.fxml", "SafeVoice - Submit Report"),
    SUCCESS("/fxml/success.fxml", "SafeVoice - Report Submitted"),
    TRACK_REPORT("/fxml/track_report.fxml", "SafeVoice - Track Report"),
    ADMIN_LOGIN("/fxml/admin_login.fxml", "SafeVoice - Admin Login"),
    ADMIN_DASHBOARD("/fxml/admin_dashboard.fxml", "SafeVoice - Admin Dashboard");

    private final String fxmlPath;
    private final String title;

    ViewPath(String fxmlPath, String title) {
        this.fxmlPath = fxmlPath;
        this.title = title;
    }

    public String getFxmlPath() {
        return fxmlPath;
    }

    public String getTitle() {
        return title;
    }
}
