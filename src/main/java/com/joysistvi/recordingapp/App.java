
package com.joysistvi.recordingapp;

import com.joysistvi.recordingapp.config.DbConnection;

// Repository imports
import com.joysistvi.recordingapp.repository.ArtistRepository;
import com.joysistvi.recordingapp.repository.ArtistRepositoryImpl;
import com.joysistvi.recordingapp.repository.AlbumRepository;
import com.joysistvi.recordingapp.repository.AlbumRepositoryImpl;
import com.joysistvi.recordingapp.repository.UserRepository;
import com.joysistvi.recordingapp.repository.UserRepositoryImpl;
import com.joysistvi.recordingapp.repository.SongRepository;
import com.joysistvi.recordingapp.repository.SongRepositoryImpl;
import com.joysistvi.recordingapp.repository.PlaylistRepository;
import com.joysistvi.recordingapp.repository.PlaylistRepositoryImpl;

// Service imports
import com.joysistvi.recordingapp.service.ArtistService;
import com.joysistvi.recordingapp.service.ArtistServiceImpl;
import com.joysistvi.recordingapp.service.AlbumService;
import com.joysistvi.recordingapp.service.AlbumServiceImpl;
import com.joysistvi.recordingapp.service.UserService;
import com.joysistvi.recordingapp.service.UserServiceImpl;
import com.joysistvi.recordingapp.service.SongService;
import com.joysistvi.recordingapp.service.SongServiceImpl;
import com.joysistvi.recordingapp.service.PlaylistService;
import com.joysistvi.recordingapp.service.PlaylistServiceImpl;

//User
import com.joysistvi.recordingapp.model.User;

//View imports
import com.joysistvi.recordingapp.view.ArtistView;
import com.joysistvi.recordingapp.view.AlbumView;
import com.joysistvi.recordingapp.view.SongView;
import com.joysistvi.recordingapp.view.UserView;
import com.joysistvi.recordingapp.view.PlaylistView;

//console util
import com.joysistvi.recordingapp.util.ConsoleUtils;

import java.util.Scanner;

public class App {

    public static void main(String[] args) {

        // DBConfig
        DbConnection dbConnection = new DbConnection();

        // Repository layer
        ArtistRepository artistRepository =
                new ArtistRepositoryImpl(dbConnection);

        AlbumRepository albumRepository =
                new AlbumRepositoryImpl(dbConnection);

        UserRepository userRepository =
                new UserRepositoryImpl(dbConnection);

        SongRepository songRepository =
                new SongRepositoryImpl(dbConnection);

        PlaylistRepository playlistRepository =
                new PlaylistRepositoryImpl(dbConnection);

        // Service layer
        ArtistService artistService =
                new ArtistServiceImpl(artistRepository);

        AlbumService albumService =
                new AlbumServiceImpl(
                        albumRepository,
                        artistRepository
                );

        UserService userService =
                new UserServiceImpl(userRepository);

        SongService songService =
                new SongServiceImpl(
                        songRepository,
                        albumRepository
                );

        PlaylistService playlistService =
                new PlaylistServiceImpl(
                        playlistRepository,
                        userRepository
                );

        // Presentation layer
        Scanner scanner = new Scanner(System.in);

        ArtistView artistView =
                new ArtistView(artistService, scanner);

        AlbumView albumView =
                new AlbumView(
                        albumService,
                        artistService,
                        scanner
                );

        SongView songView =
                new SongView(
                        songService,
                        albumService,
                        scanner
                );

        UserView userView =
                new UserView(
                        userService,
                        scanner
                );

        PlaylistView playlistView =
                new PlaylistView(
                        playlistService,
                        scanner
                );

        // Application flow
        while (true) {

            // Authenticate user
            User currentUser = showAuthMenuAndAuthenticate(
                    userService,
                    scanner
            );

            // Exit application if user selects 0
            if (currentUser == null) {

                System.out.println("\nThank you for using Recording Studio!");
                break;
            }

            ConsoleUtils.clearScreen();

            // Open dashboard after successful authentication
            dashboard(
                    currentUser,
                    scanner,
                    songView,
                    artistView,
                    albumView,
                    userView,
                    playlistView
            );
        }
    }

    private static User showAuthMenuAndAuthenticate(
            UserService userService,
            Scanner scanner) {

        ConsoleUtils.clearScreen();

        while (true) {

            System.out.println("\n========== RECORDING STUDIO ==========");
            System.out.println("\n========== By: Sison, Julian Antonio T. ==========");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("0. Exit");

            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1": {

                    System.out.println("\n=== REGISTRATION ===");

                    System.out.print("Enter Username (0 to cancel): ");
                    String username = scanner.nextLine();

                    if (username.trim().equals("0")) {
                        break;
                    }

                    System.out.print("Enter Password (0 to cancel): ");
                    String password = scanner.nextLine();

                    if (password.equals("0")) {
                        break;
                    }

                    System.out.print("Enter Email (0 to cancel): ");
                    String email = scanner.nextLine();

                    if (email.trim().equals("0")) {
                        break;
                    }

                    boolean registered = userService.createUser(
                            username,
                            password,
                            email
                    );

                    if (registered) {
                        System.out.println(
                                "Registration successful! You may now log in."
                        );
                    } else {
                        System.out.println(
                                "Registration failed. Check your inputs "
                                        + "or existing account details."
                        );
                    }

                    break;
                }

                case "2": {

                    System.out.println("\n=== LOGIN ===");

                    System.out.print("Enter Username (0 to cancel): ");
                    String username = scanner.nextLine();

                    if (username.trim().equals("0")) {
                        break;
                    }

                    System.out.print("Enter Password (0 to cancel): ");
                    String password = scanner.nextLine();

                    if (password.equals("0")) {
                        break;
                    }

                    User user = userService.loginUser(
                            username,
                            password
                    );

                    if (user == null) {

                        System.out.println(
                                "Login failed. Invalid credentials "
                                        + "or account unavailable."
                        );

                        break;
                    }

                    if (!"ADMIN".equalsIgnoreCase(user.getRole())
                            && !"USER".equalsIgnoreCase(user.getRole())) {

                        System.out.println(
                                "Login denied. Unsupported account role."
                        );

                        break;
                    }

                    ConsoleUtils.clearScreen();

                    System.out.println("\nLogin successful!");
                    System.out.println("Welcome, " + user.getUsername());
                    System.out.println("Role: " + user.getRole());

                    return user;
                }

                case "0":
                    return null;

                default:
                    System.out.println(
                            "Invalid option. Please choose again."
                    );
            }
        }
    }

    private static void dashboard(
            User currentUser,
            Scanner scanner,
            SongView songView,
            ArtistView artistView,
            AlbumView albumView,
            UserView userView,
            PlaylistView playlistView) {

        while (true) {

            System.out.println("\n========== RECORDING STUDIO DASHBOARD ==========");
            System.out.println("Logged in as: " + currentUser.getUsername());
            System.out.println("Role: " + currentUser.getRole());

            System.out.println("\n1. Song Management");
            System.out.println("2. Artist Management");
            System.out.println("3. Album Management");

            if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) {
                System.out.println("4. User Management");
            }

            System.out.println("5. Playlist Management");
            System.out.println("0. Logout");

            System.out.print("\nChoose an option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    songView.handleMenu();
                    ConsoleUtils.clearScreen();
                    break;

                case "2":
                    artistView.handleMenu();
                    ConsoleUtils.clearScreen();
                    break;

                case "3":
                    albumView.handleMenu();
                    ConsoleUtils.clearScreen();
                    break;

                case "4":

                    if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) {
                        userView.setCurrentUser(currentUser);
                        userView.handleMenu();
                        ConsoleUtils.clearScreen();

                    } else {
                        System.out.println(
                                "Access denied. Administrator privileges required."
                        );
                    }

                    break;

                case "5":
                    playlistView.handleMenu();
                    ConsoleUtils.clearScreen();
                    break;

                case "0":
                    ConsoleUtils.clearScreen();
                    System.out.println("\nLogging out...");
                    return;

                default:
                    ConsoleUtils.clearScreen();
                    System.out.println(
                            "Invalid option. Please choose again."
                    );
            }
        }
    }
}
