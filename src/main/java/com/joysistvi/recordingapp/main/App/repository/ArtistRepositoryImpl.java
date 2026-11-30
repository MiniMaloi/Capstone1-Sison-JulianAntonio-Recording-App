
package com.joysistvi.recordingapp.main.App.repository;

import com.joysistvi.recordingapp.main.App.config.DbConnection;
import com.joysistvi.recordingapp.main.App.model.Artist;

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
}
