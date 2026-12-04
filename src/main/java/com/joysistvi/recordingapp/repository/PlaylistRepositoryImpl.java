package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.Playlist;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlaylistRepositoryImpl implements PlaylistRepository {

    private final DbConnection dbConnection;

    public PlaylistRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public List<Playlist> findAllActive() {
        List<Playlist> playlists = new ArrayList<>();

        String sql = "SELECT playlists.id, playlists.name, "
                + "playlists.date_created, playlists.user_id, "
                + "users.username, playlists.is_archived "
                + "FROM playlists "
                + "INNER JOIN users "
                + "ON playlists.user_id = users.id "
                + "WHERE playlists.is_archived = 0";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {

                Playlist playlist = new Playlist();

                playlist.setId(resultSet.getInt("id"));
                playlist.setName(resultSet.getString("name"));
                playlist.setDateCreated(
                        resultSet.getTimestamp("date_created")
                );
                playlist.setUserId(resultSet.getInt("user_id"));
                playlist.setUsername(resultSet.getString("username"));
                playlist.setArchived(
                        resultSet.getBoolean("is_archived")
                );

                playlists.add(playlist);
            }

        } catch (SQLException e) {
            System.out.println("Read Active Playlists Error: "
                    + e.getMessage());
        }

        return playlists;
    }

    @Override
    public List<Playlist> findAllArchived() {
        List<Playlist> playlists = new ArrayList<>();

        String sql = "SELECT playlists.id, playlists.name, "
                + "playlists.date_created, playlists.user_id, "
                + "users.username, playlists.is_archived "
                + "FROM playlists "
                + "INNER JOIN users "
                + "ON playlists.user_id = users.id "
                + "WHERE playlists.is_archived = 1";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {

                Playlist playlist = new Playlist();

                playlist.setId(resultSet.getInt("id"));
                playlist.setName(resultSet.getString("name"));
                playlist.setDateCreated(
                        resultSet.getTimestamp("date_created")
                );
                playlist.setUserId(resultSet.getInt("user_id"));
                playlist.setUsername(resultSet.getString("username"));
                playlist.setArchived(
                        resultSet.getBoolean("is_archived")
                );

                playlists.add(playlist);
            }

        } catch (SQLException e) {
            System.out.println("Read Archived Playlists Error: "
                    + e.getMessage());
        }

        return playlists;
    }

    @Override
    public boolean save(Playlist playlist) {

        String sql = "INSERT INTO playlists (name, user_id) "
                + "VALUES (?, ?)";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, playlist.getName());
            preparedStatement.setInt(2, playlist.getUserId());

            return preparedStatement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Create Playlist Error: "
                    + e.getMessage());

            return false;
        }
    }

    @Override
    public boolean update(Playlist playlist) {

        String sql = "UPDATE playlists SET name = ?, user_id = ? "
                + "WHERE id = ? AND is_archived = 0";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, playlist.getName());
            preparedStatement.setInt(2, playlist.getUserId());
            preparedStatement.setInt(3, playlist.getId());

            return preparedStatement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Update Playlist Error: "
                    + e.getMessage());

            return false;
        }
    }

    @Override
    public boolean deleteById(int id) {

        String sql = "DELETE FROM playlists WHERE id = ?";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, id);

            return preparedStatement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Delete Playlist Error: "
                    + e.getMessage());

            return false;
        }
    }

    @Override
    public boolean archiveById(int id) {

        String sql = "UPDATE playlists SET is_archived = 1 "
                + "WHERE id = ? AND is_archived = 0";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, id);

            return preparedStatement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Archive Playlist Error: "
                    + e.getMessage());

            return false;
        }
    }

    @Override
    public boolean restoreById(int id) {

        String sql = "UPDATE playlists SET is_archived = 0 "
                + "WHERE id = ? AND is_archived = 1";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, id);

            return preparedStatement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Restore Playlist Error: "
                    + e.getMessage());

            return false;
        }
    }

    @Override
    public List<Playlist> searchByName(String keyword) {

        List<Playlist> playlists = new ArrayList<>();

        String sql = "SELECT playlists.id, playlists.name, "
                + "playlists.date_created, playlists.user_id, "
                + "users.username, playlists.is_archived "
                + "FROM playlists "
                + "INNER JOIN users "
                + "ON playlists.user_id = users.id "
                + "WHERE playlists.is_archived = 0 "
                + "AND playlists.name LIKE ?";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, "%" + keyword + "%");

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                while (resultSet.next()) {

                    Playlist playlist = new Playlist();

                    playlist.setId(resultSet.getInt("id"));
                    playlist.setName(resultSet.getString("name"));
                    playlist.setDateCreated(
                            resultSet.getTimestamp("date_created")
                    );
                    playlist.setUserId(resultSet.getInt("user_id"));
                    playlist.setUsername(resultSet.getString("username"));
                    playlist.setArchived(
                            resultSet.getBoolean("is_archived")
                    );

                    playlists.add(playlist);
                }
            }

        } catch (SQLException e) {
            System.out.println("Search Playlists Error: "
                    + e.getMessage());
        }

        return playlists;
    }
}