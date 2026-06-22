package com.safevoice.repository;

import com.safevoice.exception.DatabaseException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Singleton JDBC connection manager.
 */
public final class DatabaseConnection {

    private static DatabaseConnection instance;
    private final String url;
    private final String username;
    private final String password;

    private DatabaseConnection() throws DatabaseException {
        Properties properties = loadProperties();
        this.url = properties.getProperty("db.url");
        this.username = properties.getProperty("db.username");
        this.password = properties.getProperty("db.password");

        if (url == null || username == null || password == null) {
            throw new DatabaseException("Database configuration is incomplete. Check application.properties.");
        }
    }

    public static synchronized DatabaseConnection getInstance() throws DatabaseException {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() throws DatabaseException {
        try {
            return DriverManager.getConnection(url, username, password);
        } catch (SQLException ex) {
            throw new DatabaseException("Unable to connect to the database.", ex);
        }
    }

    private Properties loadProperties() throws DatabaseException {
        Properties properties = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (input == null) {
                throw new DatabaseException("application.properties not found on the classpath.");
            }
            properties.load(input);
            return properties;
        } catch (IOException ex) {
            throw new DatabaseException("Failed to load database configuration.", ex);
        }
    }
}
