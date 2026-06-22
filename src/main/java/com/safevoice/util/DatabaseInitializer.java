package com.safevoice.util;

import com.safevoice.exception.DatabaseException;
import com.safevoice.repository.DatabaseConnection;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * Bootstraps the SafeVoice schema on first run when tables are missing.
 */
public final class DatabaseInitializer {

    private static final String INIT_SCRIPT = "/sql/init.sql";

    private DatabaseInitializer() {
    }

    public static void initializeIfNeeded() throws DatabaseException {
        Properties properties = loadProperties();
        String baseUrl = properties.getProperty("db.url");
        String username = properties.getProperty("db.username");
        String password = properties.getProperty("db.password");

        ensureDatabaseExists(baseUrl, username, password);

        try (Connection connection = DatabaseConnection.getInstance().getConnection()) {
            if (tablesExist(connection)) {
                return;
            }
            runInitScript(connection);
            System.out.println("SafeVoice database initialized successfully.");
        } catch (SQLException ex) {
            throw new DatabaseException(
                    "Database bootstrap failed. Ensure MySQL is running and credentials in application.properties are correct.",
                    ex
            );
        }
    }

    private static void ensureDatabaseExists(String jdbcUrl, String username, String password)
            throws DatabaseException {
        String serverUrl = jdbcUrl.replaceAll("/[^/?]+\\?", "/?");

        try (Connection connection = DriverManager.getConnection(serverUrl, username, password);
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE DATABASE IF NOT EXISTS safevoice CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        } catch (SQLException ex) {
            throw new DatabaseException(
                    "Cannot connect to MySQL server. Start MySQL and verify application.properties.",
                    ex
            );
        }
    }

    private static boolean tablesExist(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             var resultSet = statement.executeQuery(
                     "SELECT COUNT(*) AS total FROM information_schema.tables " +
                             "WHERE table_schema = DATABASE() AND table_name IN ('reports', 'admin')")) {
            resultSet.next();
            return resultSet.getInt("total") == 2;
        }
    }

    private static void runInitScript(Connection connection) throws DatabaseException, SQLException {
        String script = loadScript(INIT_SCRIPT);
        String[] statements = script.split(";");

        try (Statement statement = connection.createStatement()) {
            for (String raw : statements) {
                String sql = raw.lines()
                        .filter(line -> !line.trim().startsWith("--"))
                        .collect(Collectors.joining("\n"))
                        .trim();

                if (sql.isEmpty()
                        || sql.equalsIgnoreCase("USE safevoice")
                        || sql.toUpperCase().startsWith("CREATE DATABASE")) {
                    continue;
                }
                statement.execute(sql);
            }
        }
    }

    private static Properties loadProperties() throws DatabaseException {
        Properties properties = new Properties();
        try (InputStream input = DatabaseInitializer.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (input == null) {
                throw new DatabaseException("application.properties not found.");
            }
            properties.load(input);
            return properties;
        } catch (IOException ex) {
            throw new DatabaseException("Failed to load application.properties.", ex);
        }
    }

    private static String loadScript(String resourcePath) throws DatabaseException {
        try (InputStream input = DatabaseInitializer.class.getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new DatabaseException("SQL init script not found: " + resourcePath);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        } catch (IOException ex) {
            throw new DatabaseException("Failed to read SQL init script.", ex);
        }
    }
}
