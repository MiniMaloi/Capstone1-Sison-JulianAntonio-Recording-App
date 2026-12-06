package com.joysistvi.recordingapp.view;

import com.joysistvi.recordingapp.model.Album;
import com.joysistvi.recordingapp.model.Artist;
import com.joysistvi.recordingapp.service.AlbumService;
import com.joysistvi.recordingapp.service.ArtistService;

//console util
import com.joysistvi.recordingapp.util.ConsoleUtils;
import java.util.List;
import java.util.Scanner;

public class AlbumView {

    private final AlbumService albumService;
    private final ArtistService artistService;
    private final Scanner scanner;

    public AlbumView(
            AlbumService albumService,
            ArtistService artistService,
            Scanner scanner) {

        this.albumService = albumService;
        this.artistService = artistService;
        this.scanner = scanner;
    }


    public void displayAllAlbums() {

        List<Album> albums =
                albumService.getAllActiveAlbums();

        displayAllAlbums(albums);
    }

    private void displayAllAlbums(List<Album> albums) {

        System.out.println("\n=== ACTIVE ALBUMS ===");

        if (albums.isEmpty()) {
            System.out.println("No active albums found.");
            return;
        }

        displayAlbumTable(albums);
    }

    public void displayArchivedAlbums() {

        List<Album> albums =
                albumService.getAllArchivedAlbums();

        displayArchivedAlbums(albums);
    }

    private void displayArchivedAlbums(List<Album> albums) {

        System.out.println("\n=== ARCHIVED ALBUMS ===");

        if (albums.isEmpty()) {
            System.out.println("No archived albums found.");
            return;
        }

        displayAlbumTable(albums);
    }

    private void displayAlbumTable(List<Album> albums) {

        printAlbumTableBorder();

        System.out.printf(
                "| %-5s | %-25s | %-8s | %-25s |%n",
                "ID", "Album Name", "Year", "Artist"
        );

        printAlbumTableBorder();

        for (Album album : albums) {

            System.out.printf(
                    "| %-5d | %-25s | %-8d | %-25s |%n",
                    album.getId(),
                    truncate(album.getName(), 25),
                    album.getYear(),
                    truncate(album.getArtistName(), 25)
            );
        }

        printAlbumTableBorder();
    }

    private void printAlbumTableBorder() {
        System.out.println(
                "+-------+---------------------------+----------+---------------------------+"
        );
    }

    private String truncate(String value, int maxLength) {

        if (value == null) {
            return "";
        }

        if (value.length() <= maxLength) {
            return value;
        }

        return value.substring(0, maxLength - 3) + "...";
    }

    private Integer promptForActiveArtistId() {

        // Retrieve active artists
        List<Artist> artists =
                artistService.getAllActiveArtists();

        System.out.println("\n=== AVAILABLE ARTISTS ===");

        // Check active artists
        if (artists.isEmpty()) {
            System.out.println("No active artists available.");
            return null;
        }

        // Display artists
        System.out.println("+-------+--------------------------------+");
        System.out.printf("| %-5s | %-30s |%n",
                "ID", "Artist Name");
        System.out.println("+-------+--------------------------------+");

        for (Artist artist : artists) {
            System.out.printf(
                    "| %-5d | %-30s |%n",
                    artist.getId(),
                    truncate(artist.getName(), 30)
            );
        }

        System.out.println("+-------+--------------------------------+");

        while (true) {

            System.out.println("\n0. Back");
            System.out.print("Enter Artist ID: ");

            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                return null;
            }

            try {

                int artistId = Integer.parseInt(input);

                for (Artist artist : artists) {

                    if (artist.getId() == artistId) {
                        return artistId;
                    }
                }

                System.out.println(
                        "Artist not found. Please select a valid Artist ID."
                );

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid input. Enter a numeric Artist ID or 0 to go back."
                );
            }
        }
    }

    private Integer promptForReleaseYear() {

        while (true) {

            System.out.print("\nEnter Release Year (0 to go back): ");

            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                return null;
            }

            try {
                return Integer.parseInt(input);

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid input. Please enter a numeric year or 0 to go back."
                );
            }
        }
    }

    public void promptCreateAlbum() {

        while (true) {

            System.out.println("\n=== CREATE ALBUM ===");
            System.out.println("0. Back");

            System.out.print("Enter Album Name: ");

            String name = scanner.nextLine();

            if (name.trim().equals("0")) {
                System.out.println("Returning to Album Management...");
                return;
            }

            Integer year = promptForReleaseYear();

            if (year == null) {
                System.out.println("Returning to Album Management...");
                return;
            }

            //Active artist
            Integer artistId = promptForActiveArtistId();

            if (artistId == null) {
                System.out.println("Returning to Album Management...");
                return;
            }

            boolean created = albumService.createAlbum(
                    name,
                    year,
                    artistId
            );

            if (created) {

                System.out.println("\nAlbum created successfully!");

                displayAllAlbums();

                return;

            } else {

                System.out.println(
                        "\nUnable to create album. Please try again."
                );
            }
        }
    }

    public void promptUpdateAlbum() {

        while (true) {

            List<Album> albums =
                    albumService.getAllActiveAlbums();

            displayAllAlbums(albums);

            if (albums.isEmpty()) {
                return;
            }

            System.out.println("\n0. Back");

            // Album ID
            Integer id = promptForAlbumId(
                    "Enter Album ID to update: "
            );

            if (id == null) {
                System.out.println("Returning to Album Management...");
                return;
            }

            // Find album
            Album selectedAlbum = findAlbumById(albums, id);

            if (selectedAlbum == null) {
                System.out.println(
                        "Album not found. Please select a valid ID."
                );
                continue;
            }

            System.out.println("\n=== SELECTED ALBUM ===");
            System.out.println("Album ID: " + selectedAlbum.getId());
            System.out.println("Current Name: " + selectedAlbum.getName());
            System.out.println("Current Year: " + selectedAlbum.getYear());
            System.out.println("Current Artist: " + selectedAlbum.getArtistName());

            System.out.println("\n0. Back");
            System.out.print("Enter New Album Name: ");

            String name = scanner.nextLine();

            if (name.trim().equals("0")) {
                System.out.println("Returning to Album Management...");
                return;
            }

            Integer year = promptForReleaseYear();

            if (year == null) {
                System.out.println("Returning to Album Management...");
                return;
            }

            Integer artistId = promptForActiveArtistId();

            if (artistId == null) {
                System.out.println("Returning to Album Management...");
                return;
            }

            boolean updated = albumService.updateAlbum(
                    id,
                    name,
                    year,
                    artistId
            );

            if (updated) {

                System.out.println("\nAlbum updated successfully!");

                System.out.println(
                        "Previous Name: " + selectedAlbum.getName()
                );

                System.out.println(
                        "Updated Name: " + name.trim()
                );

                displayAllAlbums();

                return;

            } else {

                System.out.println(
                        "\nUnable to update album. Please try again."
                );
            }
        }
    }

    public void promptDeleteAlbum() {

        while (true) {

            // Retrieve and display active albums
            List<Album> albums =
                    albumService.getAllActiveAlbums();

            displayAllAlbums(albums);

            if (albums.isEmpty()) {
                return;
            }

            System.out.println("\n0. Back");

            // Request Album ID
            Integer id = promptForAlbumId(
                    "Enter Album ID to delete: "
            );

            if (id == null) {
                System.out.println(
                        "Returning to Album Management..."
                );
                return;
            }

            // Find selected album
            Album selectedAlbum = findAlbumById(albums, id);

            if (selectedAlbum == null) {
                System.out.println(
                        "Album not found. Please select a valid ID."
                );
                continue;
            }

            // Display selected album
            System.out.println("\n=== SELECTED ALBUM ===");
            System.out.println("Album ID: " + selectedAlbum.getId());
            System.out.println("Album Name: " + selectedAlbum.getName());
            System.out.println("Release Year: " + selectedAlbum.getYear());
            System.out.println("Artist: " + selectedAlbum.getArtistName());

            // Ask for confirmation
            boolean confirmed = confirmAction(
                    "Permanently delete '"
                            + selectedAlbum.getName()
                            + "' (ID: " + id + ")?"
            );

            if (!confirmed) {
                System.out.println("Deletion cancelled.");
                return;
            }

            // Delete
            boolean deleted = albumService.deleteAlbum(id);

            if (deleted) {

                System.out.println("\nAlbum deleted successfully!");

                // Display refreshed album list
                displayAllAlbums();

                return;

            } else {

                System.out.println(
                        "\nUnable to delete album. Please try again."
                );
            }
        }
    }

    public void promptArchiveAlbum() {

        while (true) {
            List<Album> albums =
                    albumService.getAllActiveAlbums();

            displayAllAlbums(albums);

            if (albums.isEmpty()) {
                return;
            }

            System.out.println("\n0. Back");

            Integer id = promptForAlbumId(
                    "Enter Album ID to archive: "
            );

            if (id == null) {
                System.out.println(
                        "Returning to Album Management..."
                );
                return;
            }

            Album selectedAlbum = findAlbumById(albums, id);

            if (selectedAlbum == null) {
                System.out.println(
                        "Album not found. Please select a valid ID."
                );
                continue;
            }

            System.out.println("\n=== SELECTED ALBUM ===");
            System.out.println("Album ID: " + selectedAlbum.getId());
            System.out.println("Album Name: " + selectedAlbum.getName());
            System.out.println("Release Year: " + selectedAlbum.getYear());
            System.out.println("Artist: " + selectedAlbum.getArtistName());

            boolean confirmed = confirmAction(
                    "Archive '" + selectedAlbum.getName()
                            + "' (ID: " + id + ")?"
            );

            if (!confirmed) {
                System.out.println("Archiving cancelled.");
                return;
            }

            boolean archived = albumService.archiveAlbum(id);

            if (archived) {

                System.out.println("\nAlbum archived successfully!");

                displayAllAlbums();
                displayArchivedAlbums();

                return;

            } else {

                System.out.println(
                        "\nUnable to archive album. Please try again."
                );
            }
        }
    }

    public void promptRestoreAlbum() {

        while (true) {
            List<Album> albums =
                    albumService.getAllArchivedAlbums();

            displayArchivedAlbums(albums);

            if (albums.isEmpty()) {
                return;
            }

            System.out.println("\n0. Back");

            Integer id = promptForAlbumId(
                    "Enter Album ID to restore: "
            );

            if (id == null) {
                System.out.println(
                        "Returning to Album Management..."
                );
                return;
            }

            Album selectedAlbum = findAlbumById(albums, id);

            if (selectedAlbum == null) {
                System.out.println(
                        "Archived album not found. Please select a valid ID."
                );
                continue;
            }

            System.out.println("\n=== SELECTED ARCHIVED ALBUM ===");
            System.out.println("Album ID: " + selectedAlbum.getId());
            System.out.println("Album Name: " + selectedAlbum.getName());
            System.out.println("Release Year: " + selectedAlbum.getYear());
            System.out.println("Artist: " + selectedAlbum.getArtistName());

            boolean confirmed = confirmAction(
                    "Restore '" + selectedAlbum.getName()
                            + "' (ID: " + id + ")?"
            );

            if (!confirmed) {
                System.out.println("Restoration cancelled.");
                return;
            }

            boolean restored = albumService.restoreAlbum(id);

            if (restored) {

                System.out.println("\nAlbum restored successfully!");

                displayAllAlbums();
                displayArchivedAlbums();

                return;

            } else {

                System.out.println(
                        "\nUnable to restore album. Please try again."
                );
            }
        }
    }

    private Album findAlbumById(List<Album> albums, int id) {

        for (Album album : albums) {

            if (album.getId() == id) {
                return album;
            }
        }

        return null;
    }

    private Integer promptForAlbumId(String message) {

        while (true) {

            System.out.print(message);

            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                return null;
            }

            try {
                return Integer.parseInt(input);

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid input. Enter a numeric Album ID or 0 to go back."
                );
            }
        }
    }

    private boolean confirmAction(String message) {

        while (true) {

            System.out.print(message + " (Y/N, 0 to go back): ");

            String answer = scanner.nextLine().trim();

            if (answer.equalsIgnoreCase("Y")) {
                return true;
            }

            if (answer.equalsIgnoreCase("N") || answer.equals("0")) {
                return false;
            }

            System.out.println(
                    "Invalid choice. Please enter Y, N, or 0."
            );
        }
    }

    public void promptSearchAlbums() {

        while (true) {

            System.out.println("\n=== SEARCH ALBUMS ===");
            System.out.println("0. Back");

            System.out.print("Enter Album Name or Keyword: ");

            String keyword = scanner.nextLine().trim();

            if (keyword.equals("0")) {
                System.out.println("Returning to Album Management...");
                return;
            }

            if (keyword.isEmpty()) {
                System.out.println("Search keyword cannot be empty.");
                continue;
            }

            List<Album> albums =
                    albumService.searchAlbums(keyword);

            System.out.println("\n=== SEARCH RESULTS ===");

            if (albums.isEmpty()) {

                System.out.println(
                        "No albums found matching: " + keyword
                );

            } else {

                displayAlbumTable(albums);
            }

            System.out.println(
                    "\nPress ENTER to search again or enter 0 to go back."
            );

            String choice = scanner.nextLine().trim();

            if (choice.equals("0")) {
                return;
            }

            if (!choice.isEmpty()) {
                System.out.println(
                        "Invalid choice. Press ENTER to search again or enter 0 to go back."
                );
            }
        }
    }

    public void handleMenu() {

        ConsoleUtils.clearScreen();

        while (true) {

            System.out.println("\n=== ALBUM MANAGEMENT ===");
            System.out.println("1. View Active Albums");
            System.out.println("2. Create Album");
            System.out.println("3. Update Album");
            System.out.println("4. Search Albums");
            System.out.println("5. Archive Album");
            System.out.println("6. Restore Album");
            System.out.println("7. Delete Album");
            System.out.println("0. Back");

            int choice = promptForInt("Choose an option: ");

            switch (choice) {

                case 1:
                    ConsoleUtils.clearScreen();
                    displayAllAlbums();
                    break;

                case 2:
                    promptCreateAlbum();
                    break;

                case 3:
                    promptUpdateAlbum();
                    break;

                case 4:
                    promptSearchAlbums();
                    break;

                case 5:
                    promptArchiveAlbum();
                    break;

                case 6:
                    promptRestoreAlbum();
                    break;

                case 7:
                    promptDeleteAlbum();
                    break;

                case 0:
                    System.out.println("Returning to Dashboard...");
                    return;

                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private int promptForInt(String message) {

        while (true) {

            System.out.print(message);

            String input = scanner.nextLine().trim();

            try {
                return Integer.parseInt(input);

            } catch (NumberFormatException e) {
                System.out.println(
                        "Invalid input. Please enter a number."
                );
            }
        }
    }
}