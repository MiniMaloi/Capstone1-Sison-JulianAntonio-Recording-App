
package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.Album;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlbumRepositoryImpl implements AlbumRepository {

    private final DbConnection dbConnection;

    public AlbumRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public List<Album> findAllActive() {

        List<Album> albums = new ArrayList<>();

        String sql = "SELECT albums.id, albums.name, albums.year, "
                + "albums.artist_id, artists.name AS artist_name, "
                + "albums.is_archived "
                + "FROM albums "
                + "INNER JOIN artists "
                + "ON albums.artist_id = artists.id "
                + "WHERE albums.is_archived = 0";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql);
             ResultSet resultSet =
                     preparedStatement.executeQuery()) {

            while (resultSet.next()) {

                Album album = new Album();

                album.setId(resultSet.getInt("id"));
                album.setName(resultSet.getString("name"));
                album.setYear(resultSet.getInt("year"));
                album.setArtistId(resultSet.getInt("artist_id"));
                album.setArtistName(resultSet.getString("artist_name"));
                album.setArchived(
                        resultSet.getBoolean("is_archived")
                );

                albums.add(album);
            }

        } catch (SQLException e) {
            System.out.println(
                    "Read Albums Error: " + e.getMessage()
            );
        }

        return albums;
    }


    @Override
    public List<Album> findAllArchived() {

        List<Album> albums = new ArrayList<>();

        String sql = "SELECT albums.id, albums.name, albums.year, "
                + "albums.artist_id, artists.name AS artist_name, "
                + "albums.is_archived "
                + "FROM albums "
                + "INNER JOIN artists "
                + "ON albums.artist_id = artists.id "
                + "WHERE albums.is_archived = 1";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql);
             ResultSet resultSet =
                     preparedStatement.executeQuery()) {

            while (resultSet.next()) {

                Album album = new Album();

                album.setId(resultSet.getInt("id"));
                album.setName(resultSet.getString("name"));
                album.setYear(resultSet.getInt("year"));
                album.setArtistId(resultSet.getInt("artist_id"));
                album.setArtistName(resultSet.getString("artist_name"));
                album.setArchived(
                        resultSet.getBoolean("is_archived")
                );

                albums.add(album);
            }

        } catch (SQLException e) {
            System.out.println(
                    "Read Archived Albums Error: " + e.getMessage()
            );
        }

        return albums;
    }


    @Override
    public int save(Album album) {

        String sql = "INSERT INTO albums (name, year, artist_id) "
                + "VALUES (?, ?, ?)";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, album.getName());
            preparedStatement.setInt(2, album.getYear());
            preparedStatement.setInt(3, album.getArtistId());

            return preparedStatement.executeUpdate();

        } catch (SQLException e) {
            System.out.println(
                    "Create Album Error: " + e.getMessage()
            );
            return 0;
        }
    }

    @Override
    public int update(Album album) {

        String sql = "UPDATE albums "
                + "SET name = ?, year = ?, artist_id = ? "
                + "WHERE id = ? AND is_archived = 0";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, album.getName());
            preparedStatement.setInt(2, album.getYear());
            preparedStatement.setInt(3, album.getArtistId());
            preparedStatement.setInt(4, album.getId());

            return preparedStatement.executeUpdate();

        } catch (SQLException e) {
            System.out.println(
                    "Update Album Error: " + e.getMessage()
            );
            return 0;
        }
    }

    @Override
    public int deleteById(int id) {

        String sql = "DELETE FROM albums WHERE id = ?";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, id);

            return preparedStatement.executeUpdate();

        } catch (SQLException e) {

            System.out.println(
                    "Delete Album Error: " + e.getMessage()
            );
            return 0;
        }
    }

    @Override
    public int archiveById(int id) {

        String sql = "UPDATE albums "
                + "SET is_archived = 1 "
                + "WHERE id = ? AND is_archived = 0";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, id);

            return preparedStatement.executeUpdate();

        } catch (SQLException e) {

            System.out.println(
                    "Archive Album Error: " + e.getMessage()
            );
            return 0;
        }
    }

    @Override
    public int restoreById(int id) {

        String sql = "UPDATE albums "
                + "SET is_archived = 0 "
                + "WHERE id = ? AND is_archived = 1";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, id);

            return preparedStatement.executeUpdate();

        } catch (SQLException e) {

            System.out.println(
                    "Restore Album Error: " + e.getMessage()
            );
            return 0;
        }
    }


    @Override
    public List<Album> searchByName(String keyword) {

        List<Album> albums = new ArrayList<>();

        String sql = "SELECT albums.id, albums.name, albums.year, "
                + "albums.artist_id, artists.name AS artist_name, "
                + "albums.is_archived "
                + "FROM albums "
                + "INNER JOIN artists "
                + "ON albums.artist_id = artists.id "
                + "WHERE albums.name LIKE ? "
                + "AND albums.is_archived = 0";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, "%" + keyword + "%");

            try (ResultSet resultSet =
                         preparedStatement.executeQuery()) {

                while (resultSet.next()) {

                    Album album = new Album();

                    album.setId(resultSet.getInt("id"));
                    album.setName(resultSet.getString("name"));
                    album.setYear(resultSet.getInt("year"));
                    album.setArtistId(resultSet.getInt("artist_id"));
                    album.setArtistName(
                            resultSet.getString("artist_name")
                    );
                    album.setArchived(
                            resultSet.getBoolean("is_archived")
                    );

                    albums.add(album);
                }
            }

        } catch (SQLException e) {

            System.out.println(
                    "Search Albums Error: " + e.getMessage()
            );
        }

        return albums;
    }

}
