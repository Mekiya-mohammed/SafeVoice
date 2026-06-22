package com.safevoice.model;

public enum ReportCategory {
    BULLYING("Bullying"),
    HARASSMENT("Harassment"),
    CHEATING("Cheating"),
    FACILITY_ISSUE("Facility Issue");

    private final String displayName;

    ReportCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static ReportCategory fromDisplayName(String displayName) {
        for (ReportCategory category : values()) {
            if (category.displayName.equalsIgnoreCase(displayName)) {
                return category;
            }
        }
        throw new IllegalArgumentException("Unknown category: " + displayName);
    }

    @Override
    public String toString() {
        return displayName;
    }
}
