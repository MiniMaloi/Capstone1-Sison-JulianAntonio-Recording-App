
package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.Artist;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ArtistRepositoryImpl implements ArtistRepository {

    private final DbConnection dbConnection;

    public ArtistRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public List<Artist> findAllActive() {

        List<Artist> artists = new ArrayList<>();

        String sql = "SELECT id, name, is_archived "
                + "FROM artists WHERE is_archived = 0";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql);
             ResultSet resultSet =
                     preparedStatement.executeQuery()) {

            while (resultSet.next()) {

                Artist artist = new Artist();

                artist.setId(resultSet.getInt("id"));
                artist.setName(resultSet.getString("name"));
                artist.setArchived(
                        resultSet.getBoolean("is_archived")
                );

                artists.add(artist);
            }

        } catch (SQLException e) {
            System.out.println("Read Artists Error: "
                    + e.getMessage());
        }

        return artists;
    }


    @Override
    public List<Artist> findAllArchived() {

        List<Artist> artists = new ArrayList<>();

        String sql = "SELECT id, name, is_archived "
                + "FROM artists WHERE is_archived = 1";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql);
             ResultSet resultSet =
                     preparedStatement.executeQuery()) {

            while (resultSet.next()) {

                Artist artist = new Artist();

                artist.setId(resultSet.getInt("id"));
                artist.setName(resultSet.getString("name"));
                artist.setArchived(
                        resultSet.getBoolean("is_archived")
                );

                artists.add(artist);
            }

        } catch (SQLException e) {
            System.out.println("Read Archived Artists Error: "
                    + e.getMessage());
        }

        return artists;
    }

    @Override
    public int save(Artist artist) {

        String sql = "INSERT INTO artists (name) VALUES (?)";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, artist.getName());

            return preparedStatement.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Create Artist Error: "
                    + e.getMessage());
            return 0;
        }
    }


    @Override
    public int update(Artist artist) {

        String sql = "UPDATE artists SET name = ? "
                + "WHERE id = ? AND is_archived = 0";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, artist.getName());
            preparedStatement.setInt(2, artist.getId());

            return preparedStatement.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Update Artist Error: "
                    + e.getMessage());
            return 0;
        }
    }


    @Override
    public int deleteById(int id) {

        String sql = "DELETE FROM artists WHERE id = ?";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, id);

            return preparedStatement.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Delete Artist Error: "
                    + e.getMessage());
            return 0;
        }
    }


    @Override
    public int archiveById(int id) {

        String sql = "UPDATE artists SET is_archived = 1 "
                + "WHERE id = ? AND is_archived = 0";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, id);

            return preparedStatement.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Archive Artist Error: "
                    + e.getMessage());
            return 0;
        }
    }

    @Override
    public int restoreById(int id) {

        String sql = "UPDATE artists SET is_archived = 0 "
                + "WHERE id = ? AND is_archived = 1";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, id);

            return preparedStatement.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Restore Artist Error: "
                    + e.getMessage());
            return 0;
        }
    }


    @Override
    public List<Artist> searchByName(String keyword) {

        List<Artist> artists = new ArrayList<>();

        String sql = "SELECT id, name, is_archived "
                + "FROM artists "
                + "WHERE name LIKE ? AND is_archived = 0";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, "%" + keyword + "%");

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                while (resultSet.next()) {

                    Artist artist = new Artist();

                    artist.setId(resultSet.getInt("id"));
                    artist.setName(resultSet.getString("name"));
                    artist.setArchived(
                            resultSet.getBoolean("is_archived")
                    );

                    artists.add(artist);
                }
            }

        } catch (SQLException e) {
            System.out.println("Search Artist Error: "
                    + e.getMessage());
        }

        return artists;
    }
}
