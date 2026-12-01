
package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserRepositoryImpl implements UserRepository {

    private final DbConnection dbConnection;

    public UserRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    // Retrieve active users
    @Override
    public List<User> findAllActive() {

        String sql = "SELECT id, username, email, role, "
                + "created_at, is_archived "
                + "FROM users WHERE is_archived = 0";

        return findUsers(sql, "Read Active Users Error");
    }

    // Retrieve archived users
    @Override
    public List<User> findAllArchived() {

        String sql = "SELECT id, username, email, role, "
                + "created_at, is_archived "
                + "FROM users WHERE is_archived = 1";

        return findUsers(sql, "Read Archived Users Error");
    }

    // Find user by ID
    @Override
    public User findById(int id) {

        String sql = "SELECT id, username, email, role, "
                + "created_at, is_archived "
                + "FROM users WHERE id = ?";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, id);

            try (ResultSet resultSet =
                         preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    return mapUser(resultSet);
                }
            }

        } catch (SQLException e) {
            System.out.println("Find User Error: " + e.getMessage());
        }

        return null;
    }

    // Find user by username for authentication
    @Override
    public User findByUsername(String username) {

        String sql = "SELECT id, username, password AS password_hash, "
                + "email, role, created_at, is_archived "
                + "FROM users WHERE username = ?";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, username);

            try (ResultSet resultSet =
                         preparedStatement.executeQuery()) {

                if (resultSet.next()) {

                    User user = mapUser(resultSet);

                    user.setPasswordHash(
                            resultSet.getString("password_hash")
                    );

                    return user;
                }
            }

        } catch (SQLException e) {
            System.out.println("Find User by Username Error: "
                    + e.getMessage());
        }

        return null;
    }

    // Find user by email
    @Override
    public User findByEmail(String email) {

        String sql = "SELECT id, username, email, role, "
                + "created_at, is_archived "
                + "FROM users WHERE email = ?";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, email);

            try (ResultSet resultSet =
                         preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    return mapUser(resultSet);
                }
            }

        } catch (SQLException e) {
            System.out.println("Find User by Email Error: "
                    + e.getMessage());
        }

        return null;
    }

    // Save a new user
    @Override
    public int save(User user) {

        String sql = "INSERT INTO users "
                + "(username, password, email) "
                + "VALUES (?, ?, ?)";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, user.getUsername());
            preparedStatement.setString(2, user.getPasswordHash());
            preparedStatement.setString(3, user.getEmail());

            return preparedStatement.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Create User Error: " + e.getMessage());
            return 0;
        }
    }

    // Update username and email
    @Override
    public int update(User user) {

        String sql = "UPDATE users SET username = ?, email = ? "
                + "WHERE id = ? AND is_archived = 0";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, user.getUsername());
            preparedStatement.setString(2, user.getEmail());
            preparedStatement.setInt(3, user.getId());

            return preparedStatement.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Update User Error: " + e.getMessage());
            return 0;
        }
    }

    // Permanently delete a user
    @Override
    public int deleteById(int id) {

        String sql = "DELETE FROM users WHERE id = ?";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, id);

            return preparedStatement.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Delete User Error: " + e.getMessage());
            return 0;
        }
    }

    // Archive a user
    @Override
    public int archiveById(int id) {

        String sql = "UPDATE users SET is_archived = 1 "
                + "WHERE id = ? AND is_archived = 0";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, id);

            return preparedStatement.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Archive User Error: " + e.getMessage());
            return 0;
        }
    }

    // Restore a user
    @Override
    public int restoreById(int id) {

        String sql = "UPDATE users SET is_archived = 0 "
                + "WHERE id = ? AND is_archived = 1";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, id);

            return preparedStatement.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Restore User Error: " + e.getMessage());
            return 0;
        }
    }

    // Search active users by username or email
    @Override
    public List<User> searchByUsernameOrEmail(String keyword) {

        List<User> users = new ArrayList<>();

        String sql = "SELECT id, username, email, role, "
                + "created_at, is_archived "
                + "FROM users "
                + "WHERE is_archived = 0 "
                + "AND (username LIKE ? OR email LIKE ?)";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            String searchKeyword = "%" + keyword + "%";

            preparedStatement.setString(1, searchKeyword);
            preparedStatement.setString(2, searchKeyword);

            try (ResultSet resultSet =
                         preparedStatement.executeQuery()) {

                while (resultSet.next()) {
                    users.add(mapUser(resultSet));
                }
            }

        } catch (SQLException e) {
            System.out.println("Search Users Error: " + e.getMessage());
        }

        return users;
    }

    // Shared method for retrieving multiple users
    private List<User> findUsers(String sql, String errorMessage) {

        List<User> users = new ArrayList<>();

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql);
             ResultSet resultSet =
                     preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                users.add(mapUser(resultSet));
            }

        } catch (SQLException e) {
            System.out.println(errorMessage + ": " + e.getMessage());
        }

        return users;
    }

    // Map database records to User objects
    private User mapUser(ResultSet resultSet) throws SQLException {

        User user = new User();

        user.setId(resultSet.getInt("id"));
        user.setUsername(resultSet.getString("username"));
        user.setEmail(resultSet.getString("email"));
        user.setRole(resultSet.getString("role"));
        user.setCreatedAt(resultSet.getTimestamp("created_at"));
        user.setArchived(resultSet.getBoolean("is_archived"));

        return user;
    }
}
