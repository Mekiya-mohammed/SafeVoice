package com.safevoice.repository;

import com.safevoice.exception.DatabaseException;
import com.safevoice.model.Admin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Data access object for the admin table.
 */
public class AdminDAO {

    private final DatabaseConnection databaseConnection;

    public AdminDAO() throws DatabaseException {
        this.databaseConnection = DatabaseConnection.getInstance();
    }

    public Optional<Admin> authenticate(String username, String password) throws DatabaseException {
        String sql = "SELECT admin_id, username, password FROM admin WHERE username = ? AND password = ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username.trim());
            statement.setString(2, password);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Admin admin = new Admin(
                            resultSet.getInt("admin_id"),
                            resultSet.getString("username"),
                            resultSet.getString("password")
                    );
                    return Optional.of(admin);
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to authenticate admin.", ex);
        }
    }
}
