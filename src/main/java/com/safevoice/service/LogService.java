package com.safevoice.service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Streams-based service for reading, filtering, and sorting application audit logs.
 */
public class LogService {

    private final FileHandler fileHandler;

    public LogService() {
        this.fileHandler = new FileHandler();
    }

    public List<String> getAllLogs() {
        return fileHandler.readAllLogs();
    }

    public List<String> getRecentLogs(int limit) {
        return fileHandler.readAllLogs().stream()
                .sorted(Comparator.reverseOrder())
                .limit(limit)
                .collect(Collectors.toList());
    }

    public List<String> filterLogs(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return getRecentLogs(50);
        }

        String normalized = keyword.trim().toLowerCase();
        return fileHandler.readAllLogs().stream()
                .filter(line -> line.toLowerCase().contains(normalized))
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());
    }

    public long countLogsContaining(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return fileHandler.readAllLogs().size();
        }

        String normalized = keyword.trim().toLowerCase();
        return fileHandler.readAllLogs().stream()
                .filter(line -> line.toLowerCase().contains(normalized))
                .count();
    }
}
