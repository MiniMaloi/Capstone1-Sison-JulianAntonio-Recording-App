package com.joysistvi.recordingapp.main.App.main;
import org.mindrot.jbcrypt.BCrypt;
import java.sql.*;
//import java.util.Scanner;

public class Main {
    //static Scanner scanner = new Scanner(System.in);
    private static final String URL =
            "jdbc:mysql://localhost:3306/recording_studio_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void main(String[] args) {

        System.out.println("=== Recording Studio ===");
//            // --- Testing Albums CRUD ---
//            System.out.println("--- Viewing All Albums ---");
//            viewAllAlbums();
//            System.out.println("--- Creating an Albums ---");
//            createAlbum("Coco", 1990, 1);
//            System.out.println("--- Updating an Album ---");
//            updateAlbum(5, "Coco (Remastered)", 1995, 1);
//            System.out.println("--- Deleting an album... ---");

//            // --- Testing Artists CRUD ---
//            System.out.println("--- Viewing all artists ---");
//            viewAllArtists();
//            System.out.println("--- Creating an artist ---");
//            createArtist("IV of Spades");
//            System.out.println("--- Updating an artist ---");
//            updateArtist(5, "IV Of Spades");
//            System.out.println("--- Deleting an artist... ---");
//

        System.out.println("=== Validation Testing ===");
        // create guard clause testing
        createArtist("");
        createArtist("   ");
        createArtist(null);
        createAlbum("", 2020, 1);
        createAlbum(null, 2020, 1);
        createAlbum("Test Album", 1300, 1);
        createAlbum("Test Album", 2020, -1);

        //update guard clause testing
        updateArtist(-2, "Test Artist");
        updateArtist(1, "");
        updateAlbum(0, "Test Album", 2020, 1);
        updateAlbum(1, "   ", 2020, 1);

        //delete guard clause testing
        deleteAlbum(-5);
        deleteArtist(0);

        //search guard clause testing
        searchArtist("");
        searchArtist("   ");
        searchArtist(null);
        searchArtist("BINI");

        searchAlbum("");
        searchAlbum("   ");
        searchAlbum(null);
        searchAlbum("Kupal Destroyer");

        //artists archiving and restoring guard clause testing
        archiveArtist(0);
        archiveArtist(-1);
        restoreArtist(0);
        restoreArtist(-2);

        //album archiving and restoring guard clause testing
        archiveAlbum(0);
        archiveAlbum(-24);
        restoreAlbum(0);
        restoreAlbum(-2);

        //archiving and searching guard clause testing T-T
        archiveArtist(12);
        searchArtist("Session 2 Test Artist");
        restoreArtist(12);
        searchArtist("Session 2 Test Artist");

        // User guard clause testing
        createUser("", "password123", "test@example.com");
        createUser(null, "password123", "test@example.com");
        createUser("testuser", "password123", "");
        createUser("testuser", "password123", "invalidemail");
        createUser("testuser", "123", "test@example.com");
        createUser("testuser", null, "test@example.com");

        createUser( "test01",
                    "Password123!",
                    "test01@gmail.com");

        // Login guard clause testing
        loginUser("", "Learning123!");
        loginUser(null, "Learning123!");
        loginUser("test01", "");
        loginUser("test01", null);

        loginUser("test01", "Password123!");
        loginUser("test01", "WrongPassword123");

    }

    // Reading records only / find album and artists by ID
//            viewAllAlbums();
//            viewAllArtists();
//            System.out.print("Enter the ID of the Artist: ");
//            int artistID = scanner.nextInt();
//            getArtistById(artistID);
//            System.out.print("Enter the ID of the Album: ");
//            int albumID = scanner.nextInt();
//            getAlbumById(albumID);

    public static void updateAlbum(int id, String name,
                                   int year, int artistId) {
        //album ID
        if (id <= 0) {
            System.out.println("Validation Error: Album ID must be greater than 0.");
            return;
        }

        // Name
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Validation Error: Album name is required.");
            return;
        }

        // Year
        if (year < 1600 || year > 2100) {
            System.out.println("Validation Error: Invalid release year.");
            return;
        }

        //artist ID
        if (artistId <= 0) {
            System.out.println("Validation Error: Artist ID must be greater than 0.");
            return;
        }

        String sql = "UPDATE albums SET name = ?, year = ?, "
                + "artist_id = ? WHERE id = ?";

        try (Connection connection = connect();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, name);
            preparedStatement.setInt(2, year);
            preparedStatement.setInt(3, artistId);
            preparedStatement.setInt(4, id);

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Album ID " + id
                        + " updated successfully!");
                viewAllAlbums();
            } else {
                System.out.println("No album found with ID " + id + ".");
            }

        } catch (SQLException e) {
            System.out.println("Update Album: " + e.getMessage());
        }
    }


    public static void createAlbum(String name, int year, int artistId) {
        // name
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Validation Error: Album name is required.");
            return;
        }
        // Year
        if (year < 1600 || year > 2100) {
            System.out.println("Validation Error: Invalid release year.");
            return;
        }
        // Artist ID
        if (artistId <= 0) {
            System.out.println("Validation Error: Artist ID must be greater than 0.");
            return;
        }

        String sql = "INSERT INTO albums (name, year, artist_id) "
                + "VALUES (?, ?, ?)";

        try (Connection connection = connect();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, name);
            preparedStatement.setInt(2, year);
            preparedStatement.setInt(3, artistId);

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Album: " + name
                        + " created successfully!");
                viewAllAlbums();
            }

        } catch (SQLException e) {
            System.out.println("Create Album: " + e.getMessage());
        }
    }



    public static void viewAllAlbums() {

        String sql = "SELECT id, name, year, artist_id FROM albums";

        try (Connection connection = connect();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            System.out.println("\n----- Albums -----");

            System.out.printf("%-4s %-45s %-6s %-10s%n",
                    "ID", "Album Name", "Year", "Artist ID");

            while (resultSet.next()) {

                int id = resultSet.getInt("id");
                String name = resultSet.getString("name");
                int year = resultSet.getInt("year");
                int artistId = resultSet.getInt("artist_id");

                System.out.printf("%-4d %-45s %-6d %-10d%n",
                        id, name, year, artistId);
            }

        } catch (SQLException e) {
            System.out.println("View Albums: " + e.getMessage());
        }
    }

    public static void deleteAlbum(int id) {
        // Guard clause
        if (id <= 0) {
            System.out.println("Validation Error: Album ID must be greater than 0.");
            return;
        }

        String sql = "DELETE FROM albums WHERE id = ?";

        try (Connection connection = connect();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, id);

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Album ID " + id
                        + " deleted successfully!");
                viewAllAlbums();
            } else {
                System.out.println("No album found with ID " + id + ".");
            }

        } catch (SQLException e) {
            System.out.println("Delete Album: " + e.getMessage());
        }
    }


    public static void viewAllArtists() {
        String sql = "SELECT id, name FROM artists";

        try (Connection connection = connect();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            System.out.println("\n----- Artists -----");

            System.out.printf("%-4s %-25s%n",
                    "ID", "Artist Name");

            while (resultSet.next()) {

                int id = resultSet.getInt("id");
                String name = resultSet.getString("name");

                System.out.printf("%-4d %-25s%n", id, name);
            }

        } catch (SQLException e) {
            System.out.println("View Artists: " + e.getMessage());
        }
    }


    public static void createArtist(String name) {
        // Guard clause
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Validation Error: Artist name is required.");
            return;
        }

        String sql = "INSERT INTO artists (name) VALUES (?)";

        try (Connection connection = connect();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, name);

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Artist: " + name
                        + " created successfully!");
                viewAllArtists();
            }

        } catch (SQLException e) {
            System.out.println("Create Artist: " + e.getMessage());
        }
    }


    public static void updateArtist(int id, String name) {
        // Guard clause
        if (id <= 0) {
            System.out.println("Validation Error: Artist ID must be greater than 0.");
            return;
        }

        if (name == null || name.trim().isEmpty()) {
            System.out.println("Validation Error: Artist name is required.");
            return;
        }

        String sql = "UPDATE artists SET name = ? WHERE id = ?";

        try (Connection connection = connect();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, name);
            preparedStatement.setInt(2, id);

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Artist ID " + id
                        + " updated successfully!");
                viewAllArtists();
            } else {
                System.out.println("No artist found with ID " + id + ".");
            }

        } catch (SQLException e) {
            System.out.println("Update Artist: " + e.getMessage());
        }
    }


    public static void deleteArtist(int id) {
        // Guard clause
        if (id <= 0) {
            System.out.println("Validation Error: Artist ID must be greater than 0.");
            return;
        }

        String sql = "DELETE FROM artists WHERE id = ?";

        try (Connection connection = connect();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, id);

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Artist ID " + id
                        + " deleted successfully!");
                viewAllArtists();
            } else {
                System.out.println("No artist found with ID " + id + ".");
            }

        } catch (SQLException e) {
            System.out.println("Delete Artist: " + e.getMessage());
        }
    }


    public static void getArtistById(int id) {
        // Guard clause
        if (id <= 0) {
            System.out.println("Validation Error: Artist ID must be greater than 0.");
            return;
        }

        String sql = "SELECT id, name FROM artists WHERE id = ?";

        try (Connection connection = connect();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, id);

            try (ResultSet resultSet =
                         preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    System.out.println("Artist ID: "
                            + resultSet.getInt("id"));

                    System.out.println("Artist Name: "
                            + resultSet.getString("name"));
                } else {
                    System.out.println("No artist found with ID "
                            + id + ".");
                }
            }

        } catch (SQLException e) {
            System.out.println("Get Artist: " + e.getMessage());
        }
    }

    public static void getAlbumById(int id) {
        // Guard clause
        if (id <= 0) {
            System.out.println("Validation Error: Album ID must be greater than 0.");
            return;
        }

        String sql = "SELECT id, name, year, artist_id "
                + "FROM albums WHERE id = ?";

        try (Connection connection = connect();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, id);

            try (ResultSet resultSet =
                         preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    System.out.println("Album ID: "
                            + resultSet.getInt("id"));

                    System.out.println("Album Name: "
                            + resultSet.getString("name"));

                    System.out.println("Year: "
                            + resultSet.getInt("year"));

                    System.out.println("Artist ID: "
                            + resultSet.getInt("artist_id"));
                } else {
                    System.out.println("No album found with ID "
                            + id + ".");
                }
            }

        } catch (SQLException e) {
            System.out.println("Get Album: " + e.getMessage());
        }
    }


    public static void searchArtist(String keyword) {

        // Guard clause
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword is required.");
            return;
        }

        String sql = "SELECT id, name FROM artists "
                + "WHERE is_archived = 0 AND name LIKE ? "
                + "ORDER BY id ASC";

        try (Connection connection = connect();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, "%" + keyword.trim() + "%");

            try (ResultSet resultSet =
                         preparedStatement.executeQuery()) {

                boolean found = false;

                while (resultSet.next()) {

                    found = true;

                    int id = resultSet.getInt("id");
                    String name = resultSet.getString("name");

                    System.out.println(id + " - " + name);
                }

                if (!found) {
                    System.out.println("No matching artists found.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Search Artist: " + e.getMessage());
        }
    }

    public static void searchAlbum(String keyword) {

        // Guard clause
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword is required.");
            return;
        }

//        Without JOIN (Experiment :P)
//        String sql = "SELECT id, name, year, artist_id FROM albums "
//                + "WHERE is_archived = 0 AND name LIKE ? "
//                + "ORDER BY id ASC";


        String sql = "SELECT albums.id, albums.name, albums.year, "
                + "albums.artist_id, artists.name AS artist_name "
                + "FROM albums "
                + "JOIN artists ON albums.artist_id = artists.id "
                + "WHERE albums.is_archived = 0 AND albums.name LIKE ? "
                + "ORDER BY albums.id ASC";


        try (Connection connection = connect();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, "%" + keyword.trim() + "%");

            try (ResultSet resultSet =
                         preparedStatement.executeQuery()) {

                boolean found = false;

                while (resultSet.next()) {

                    found = true;

                    int id = resultSet.getInt("id");
                    String name = resultSet.getString("name");
                    int year = resultSet.getInt("year");
                    int artistId = resultSet.getInt("artist_id");
                    String artist = resultSet.getString("artist_name");

                    System.out.println( id + " - " + name + " (" +
                                        year + ") " + "by: " + artist +
                                        " | " + "Artist ID: " + artistId);
                }

                if (!found) {
                    System.out.println("No matching albums found.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Search Album: " + e.getMessage());
        }
    }


    public static void archiveArtist(int id) {

        // Guard clause
        if (id <= 0) {
            System.out.println("Validation Error: Artist ID must be greater than 0.");
            return;
        }

        String sql = "UPDATE artists SET is_archived = 1 "
                + "WHERE id = ? AND is_archived = 0";

        try (Connection connection = connect();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, id);

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Artist archived successfully!");
            } else {
                System.out.println("Artist not found or already archived.");
            }

        } catch (SQLException e) {
            System.out.println("Archive Artist: " + e.getMessage());
        }
    }

    public static void restoreArtist(int id) {

        // Guard clause
        if (id <= 0) {
            System.out.println("Validation Error: Artist ID must be greater than 0.");
            return;
        }

        String sql = "UPDATE artists SET is_archived = 0 "
                + "WHERE id = ? AND is_archived = 1";

        try (Connection connection = connect();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, id);

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Artist restored successfully!");
            } else {
                System.out.println("Artist not found or already active.");
            }

        } catch (SQLException e) {
            System.out.println("Restore Artist: " + e.getMessage());
        }
    }

    public static void archiveAlbum(int id) {

        // Guard clause
        if (id <= 0) {
            System.out.println("Validation Error: Album ID must be greater than 0.");
            return;
        }

        String sql = "UPDATE albums SET is_archived = 1 "
                + "WHERE id = ? AND is_archived = 0";

        try (Connection connection = connect();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, id);

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Album archived successfully!");
            } else {
                System.out.println("Album not found or already archived.");
            }

        } catch (SQLException e) {
            System.out.println("Archive Album: " + e.getMessage());
        }
    }

    public static void restoreAlbum(int id) {

        // Guard clause
        if (id <= 0) {
            System.out.println("Validation Error: Album ID must be greater than 0.");
            return;
        }

        String sql = "UPDATE albums SET is_archived = 0 "
                + "WHERE id = ? AND is_archived = 1";

        try (Connection connection = connect();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, id);

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Album restored successfully!");
            } else {
                System.out.println("Album not found or already active.");
            }

        } catch (SQLException e) {
            System.out.println("Restore Album: " + e.getMessage());
        }
    }

    public static void createUser(String uname, String rawPassword, String email) {

        // Username
        if (uname == null || uname.trim().isEmpty()) {
            System.out.println("Validation Error: Username is required.");
            return;
        }

        // Email
        if (email == null || email.trim().isEmpty()) {
            System.out.println("Validation Error: Email is required.");
            return;
        }

        // Email format
        if (!email.contains("@") || !email.contains(".")) {
            System.out.println("Validation Error: Invalid email format.");
            return;
        }

        // raw password
        if (rawPassword == null || rawPassword.length() < 6) {
            System.out.println("Validation Error: Password must have at least 6 characters.");
            return;
        }

        String hashedPassword = BCrypt.hashpw(rawPassword, BCrypt.gensalt());

        String sql = "INSERT INTO users (username, password, email) VALUES (?, ?, ?)";

        try (Connection connection = connect();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, uname.trim());
            preparedStatement.setString(2, hashedPassword);
            preparedStatement.setString(3, email.trim());

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("User registered successfully!");
            }

        } catch (SQLException e) {
            System.out.println("Create User: " + e.getMessage());
        }
    }

    public static void loginUser(String uname, String candidatePassword) {

        // Username
        if (uname == null || uname.trim().isEmpty()) {
            System.out.println("Validation Error: Username is required.");
            return;
        }

        // Password
        if (candidatePassword == null || candidatePassword.isEmpty()) {
            System.out.println("Validation Error: Password is required.");
            return;
        }

        String sql = "SELECT password, role FROM users WHERE username = ?";

        try (Connection connection = connect();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, uname.trim());

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if (!resultSet.next()) {
                    System.out.println("Invalid username or password.");
                    return;
                }

                String savedHash = resultSet.getString("password");
                String role = resultSet.getString("role");

                boolean passwordMatches;

                try {
                    passwordMatches = savedHash != null
                            && BCrypt.checkpw(candidatePassword, savedHash);
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid username or password.");
                    return;
                }

                if (passwordMatches) {
                    System.out.println("Login successful! Role: " + role);
                } else {
                    System.out.println("Invalid username or password.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Login User: " + e.getMessage());
        }
    }

}
