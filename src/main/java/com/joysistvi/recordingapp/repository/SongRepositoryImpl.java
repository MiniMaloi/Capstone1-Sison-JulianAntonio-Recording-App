    package com.joysistvi.recordingapp.repository;

    import com.joysistvi.recordingapp.config.DbConnection;
    import com.joysistvi.recordingapp.model.Artist;
    import com.joysistvi.recordingapp.model.Song;

    import java.sql.*;
    import java.util.ArrayList;
    import java.util.List;

    public class SongRepositoryImpl implements SongRepository {

        private final DbConnection dbConnection;

        public SongRepositoryImpl(DbConnection dbConnection) {
            this.dbConnection = dbConnection;
        }


        @Override
        public List<Song> findAllActive() {

            List<Song> songs = new ArrayList<>();

            String sql = "SELECT songs.id, songs.title, songs.genre, "
                    + "songs.length, songs.album_id, "
                    + "albums.name AS album_name, "
                    + "songs.is_archived "
                    + "FROM songs "
                    + "INNER JOIN albums "
                    + "ON songs.album_id = albums.id "
                    + "WHERE songs.is_archived = 0";

            try (Connection connection = dbConnection.getConnection();
                 PreparedStatement preparedStatement =
                         connection.prepareStatement(sql);
                 ResultSet resultSet =
                         preparedStatement.executeQuery()) {

                while (resultSet.next()) {

                    Song song = new Song();

                    song.setId(resultSet.getInt("id"));
                    song.setTitle(resultSet.getString("title"));
                    song.setGenre(resultSet.getString("genre"));
                    song.setLength(resultSet.getString("length"));
                    song.setAlbumId(resultSet.getInt("album_id"));
                    song.setAlbumName(resultSet.getString("album_name"));
                    song.setArchived(
                            resultSet.getBoolean("is_archived")
                    );

                    songs.add(song);
                }

            } catch (SQLException e) {
                System.out.println("Read Songs Error: "
                        + e.getMessage());
            }

            return songs;
        }

        @Override
        public List<Song> findAllArchived() {

            List<Song> songs = new ArrayList<>();

            String sql = "SELECT songs.id, songs.title, songs.genre, "
                    + "songs.length, songs.album_id, "
                    + "albums.name AS album_name, "
                    + "songs.is_archived "
                    + "FROM songs "
                    + "INNER JOIN albums "
                    + "ON songs.album_id = albums.id "
                    + "WHERE songs.is_archived = 1";

            try (Connection connection = dbConnection.getConnection();
                 PreparedStatement preparedStatement =
                         connection.prepareStatement(sql);
                 ResultSet resultSet =
                         preparedStatement.executeQuery()) {

                while (resultSet.next()) {

                    Song song = new Song();

                    song.setId(resultSet.getInt("id"));
                    song.setTitle(resultSet.getString("title"));
                    song.setGenre(resultSet.getString("genre"));
                    song.setLength(resultSet.getString("length"));
                    song.setAlbumId(resultSet.getInt("album_id"));
                    song.setAlbumName(resultSet.getString("album_name"));
                    song.setArchived(
                            resultSet.getBoolean("is_archived")
                    );

                    songs.add(song);
                }

            } catch (SQLException e) {
                System.out.println("Read Songs Error: "
                        + e.getMessage());
            }

            return songs;
        }


        @Override
        public int save(Song song) {

            String sql = "INSERT INTO songs "
                    + "(title, genre, length, album_id) "
                    + "VALUES (?, ?, ?, ?)";

            try (Connection connection = dbConnection.getConnection();
                 PreparedStatement preparedStatement =
                         connection.prepareStatement(sql)) {

                preparedStatement.setString(1, song.getTitle());
                preparedStatement.setString(2, song.getGenre());
                preparedStatement.setString(3, song.getLength());
                preparedStatement.setInt(4, song.getAlbumId());

                return preparedStatement.executeUpdate();

            } catch (SQLException e) {
                System.out.println("Save Song Error: "
                        + e.getMessage());
                return 0;
            }
        }

        @Override
        public int update(Song song) {

            String sql = "UPDATE songs " +
                    "SET title = ?, genre = ?, length = ?, album_id = ? " +
                    "WHERE id = ? AND is_archived = 0;";

            try (Connection connection = dbConnection.getConnection();
                 PreparedStatement preparedStatement =
                         connection.prepareStatement(sql)) {

                preparedStatement.setString(1, song.getTitle());
                preparedStatement.setString(2, song.getGenre());
                preparedStatement.setString(3, song.getLength());
                preparedStatement.setInt(4, song.getAlbumId());
                preparedStatement.setInt(5, song.getId());

                return preparedStatement.executeUpdate();

            } catch (SQLException e) {
                System.out.println("Update Song Error: "
                        + e.getMessage());
                return 0;
            }
        }
        @Override
        public int deleteById(int id) {

            String sql = "DELETE FROM songs WHERE id = ?";

            try (Connection connection = dbConnection.getConnection();
                 PreparedStatement preparedStatement =
                         connection.prepareStatement(sql)) {

                preparedStatement.setInt(1, id);

                return preparedStatement.executeUpdate();

            } catch (SQLException e) {
                System.out.println("Delete Song Error: "
                        + e.getMessage());
                return 0;
            }
        }


        @Override
        public int archiveById(int id) {

            String sql = "UPDATE songs " +
                    "SET is_archived = 1 " +
                    "WHERE id = ? AND is_archived = 0;";

            try (Connection connection = dbConnection.getConnection();
                 PreparedStatement preparedStatement =
                         connection.prepareStatement(sql)) {

                preparedStatement.setInt(1, id);

                return preparedStatement.executeUpdate();

            } catch (SQLException e) {
                System.out.println("Archive Songs Error: "
                        + e.getMessage());
                return 0;
            }
        }

        @Override
        public int restoreById(int id) {

            String sql = "UPDATE songs " +
                    "SET is_archived = 0 " +
                    "WHERE id = ? AND is_archived = 1;";

            try (Connection connection = dbConnection.getConnection();
                 PreparedStatement preparedStatement =
                         connection.prepareStatement(sql)) {

                preparedStatement.setInt(1, id);

                return preparedStatement.executeUpdate();

            } catch (SQLException e) {
                System.out.println("Restore Song Error: "
                        + e.getMessage());
                return 0;
            }
        }

        @Override
        public List<Song> searchByTitle(String keyword) {

            List<Song> songs = new ArrayList<>();

            String sql = "SELECT songs.id, songs.title, songs.genre, "
                    + "songs.length, songs.album_id, "
                    + "albums.name AS album_name, "
                    + "songs.is_archived "
                    + "FROM songs "
                    + "INNER JOIN albums "
                    + "ON songs.album_id = albums.id "
                    + "WHERE songs.title LIKE ? "
                    + "AND songs.is_archived = 0";

            try (Connection connection = dbConnection.getConnection();
                 PreparedStatement preparedStatement =
                         connection.prepareStatement(sql)) {

                preparedStatement.setString(1, "%" + keyword + "%");

                try (ResultSet resultSet =
                             preparedStatement.executeQuery()) {

                    while (resultSet.next()) {

                        Song song = new Song();

                        song.setId(resultSet.getInt("id"));
                        song.setTitle(resultSet.getString("title"));
                        song.setGenre(resultSet.getString("genre"));
                        song.setLength(resultSet.getString("length"));
                        song.setAlbumId(resultSet.getInt("album_id"));
                        song.setAlbumName(
                                resultSet.getString("album_name")
                        );
                        song.setArchived(
                                resultSet.getBoolean("is_archived")
                        );

                        songs.add(song);
                    }
                }

            } catch (SQLException e) {
                System.out.println("Search Song Error: "
                        + e.getMessage());
            }

            return songs;
        }
    }