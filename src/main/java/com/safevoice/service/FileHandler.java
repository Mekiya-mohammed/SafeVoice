package com.safevoice.service;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Handles plain-text logging and evidence file streaming.
 */
public class FileHandler {

    private static final DateTimeFormatter LOG_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Path LOG_FILE = Path.of("logs.txt");
    private static final Path UPLOADS_DIR = Path.of("uploads");

    public FileHandler() {
        ensureDirectoriesExist();
    }

    public void logEvent(String message) {
        String entry = "[%s] %s%n".formatted(LocalDateTime.now().format(LOG_FORMAT), message);

        try (BufferedWriter writer = Files.newBufferedWriter(
                LOG_FILE,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {
            writer.write(entry);
        } catch (IOException ex) {
            System.err.println("Failed to write log entry: " + ex.getMessage());
        }
    }

    public String saveEvidence(java.io.File sourceFile) throws IOException {
        if (sourceFile == null || !sourceFile.exists()) {
            return null;
        }

        String safeName = System.currentTimeMillis() + "_" + sourceFile.getName();
        Path destination = UPLOADS_DIR.resolve(safeName);

        try (var inputStream = Files.newInputStream(sourceFile.toPath())) {
            Files.copy(inputStream, destination, StandardCopyOption.REPLACE_EXISTING);
        }

        logEvent("Evidence saved: " + safeName);
        return destination.toString();
    }

    public List<String> readAllLogs() {
        if (!Files.exists(LOG_FILE)) {
            return List.of();
        }

        try (Stream<String> lines = Files.lines(LOG_FILE, StandardCharsets.UTF_8)) {
            return lines
                    .filter(line -> !line.isBlank())
                    .collect(Collectors.toList());
        } catch (IOException ex) {
            System.err.println("Failed to read log file: " + ex.getMessage());
            return List.of();
        }
    }

    private void ensureDirectoriesExist() {
        try {
            Files.createDirectories(UPLOADS_DIR);
            if (!Files.exists(LOG_FILE)) {
                Files.createFile(LOG_FILE);
            }
        } catch (IOException ex) {
            System.err.println("Failed to initialize file directories: " + ex.getMessage());
        }
    }
}
