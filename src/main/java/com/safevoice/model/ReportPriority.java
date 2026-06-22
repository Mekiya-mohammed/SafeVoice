package com.safevoice.model;

public enum ReportPriority {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
    CRITICAL("Critical");

    private final String displayName;

    ReportPriority(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static ReportPriority fromDisplayName(String displayName) {
        for (ReportPriority priority : values()) {
            if (priority.displayName.equalsIgnoreCase(displayName)) {
                return priority;
            }
        }
        throw new IllegalArgumentException("Unknown priority: " + displayName);
    }

    @Override
    public String toString() {
        return displayName;
    }
}
