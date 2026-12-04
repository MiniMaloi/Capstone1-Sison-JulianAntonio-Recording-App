package com.joysistvi.recordingapp.view;

import com.joysistvi.recordingapp.model.Artist;
import com.joysistvi.recordingapp.service.ArtistService;
import com.joysistvi.recordingapp.service.AlbumService;
import com.joysistvi.recordingapp.service.UserService;
import com.joysistvi.recordingapp.service.SongService;
import com.joysistvi.recordingapp.service.PlaylistService;

import java.util.List;
import java.util.Scanner;

public class ArtistView {

    private final ArtistService artistService;
    private final Scanner scanner = new Scanner(System.in);

    private final AlbumView albumView;
    private final UserView userView;
    private final SongView songView;
    private final PlaylistView playlistView;

    public ArtistView(
            ArtistService artistService,
            AlbumService albumService,
            UserService userService,
            SongService songService,
            PlaylistService playlistService) {

        this.artistService = artistService;

        this.albumView = new AlbumView(
                albumService,
                artistService,
                scanner
        );

        this.userView = new UserView(
                userService,
                scanner
        );

        this.songView = new SongView(
                songService,
                albumService,
                scanner
        );

        this.playlistView = new PlaylistView(
                playlistService,
                scanner
        );
    }

    public void displayAllArtists() {

        List<Artist> artists =
                artistService.getAllActiveArtists();

        displayAllArtists(artists);
    }

    private void displayAllArtists(List<Artist> artists) {

        System.out.println("\n=== ACTIVE ARTISTS ===");

        if (artists.isEmpty()) {
            System.out.println("No active artists found.");
            return;
        }

        System.out.printf("%-5s %-30s%n",
                "ID", "Artist Name");

        for (Artist artist : artists) {

            System.out.printf("%-5d %-30s%n",
                    artist.getId(),
                    artist.getName());
        }
    }

    public void promptCreateArtist() {

        while (true) {

            displayBackOption();

            System.out.print("Enter Artist Name (0 to go back): ");

            String name = scanner.nextLine();

            if (name.trim().equals("0")) {
                //System.out.println("Returning to Artist Management...");
                System.out.println("Returning to Main Menu...");
                return;
            }

            boolean created = artistService.createArtist(name);

            if (created) {

                System.out.println("Artist created successfully!");

                displayAllArtists();
                return;

            } else {

                System.out.println(
                        "Unable to create artist. Please try again."
                );
            }
        }
    }

    public void displayArchivedArtists() {

        List<Artist> artists =
                artistService.getAllArchivedArtists();

        displayArchivedArtists(artists);
    }

    private void displayArchivedArtists(List<Artist> artists) {

        System.out.println("\n=== ARCHIVED ARTISTS ===");

        if (artists.isEmpty()) {
            System.out.println("No archived artists found.");
            return;
        }

        System.out.printf("%-5s %-30s%n",
                "ID", "Artist Name");

        for (Artist artist : artists) {

            System.out.printf("%-5d %-30s%n",
                    artist.getId(),
                    artist.getName());
        }
    }

    public void promptRestoreArtist() {

        while (true) {

            List<Artist> archivedArtists =
                    artistService.getAllArchivedArtists();

            displayArchivedArtists(archivedArtists);

            if (archivedArtists.isEmpty()) {
                return;
            }

            displayBackOption();

            Integer id = promptForArtistId(
                    "Enter Artist ID to restore: "
            );

            if (id == null) {
                //System.out.println("Returning to Artist Management...");
                System.out.println("Returning to Main Menu...");
                return;
            }

            Artist selectedArtist =
                    findArtistById(archivedArtists, id);

            if (selectedArtist == null) {
                System.out.println(
                        "Archived artist not found. Please try again."
                );
                continue;
            }

            boolean confirmed = confirmAction(
                    "Restore '" + selectedArtist.getName()
                            + "' (ID: " + id + ")?"
            );

            if (!confirmed) {
                System.out.println("Restoration cancelled.");
                return;
            }

            boolean restored = artistService.restoreArtist(id);

            if (restored) {

                System.out.println("Artist restored successfully!");

                displayAllArtists();
                displayArchivedArtists();

                return;

            } else {

                System.out.println(
                        "Unable to restore artist. Please try again."
                );
            }
        }
    }

    public void promptUpdateArtist() {

        while (true) {

            List<Artist> artists =
                    artistService.getAllActiveArtists();

            displayAllArtists(artists);

            if (artists.isEmpty()) {
                return;
            }

            displayBackOption();

            Integer id = promptForArtistId(
                    "Enter Artist ID to update: "
            );

            if (id == null) {
                //System.out.println("Returning to Artist Management...");
                System.out.println("Returning to Main Menu...");
                return;
            }

            Artist selectedArtist = findArtistById(artists, id);

            if (selectedArtist == null) {
                System.out.println("Artist not found. Please try again.");
                continue;
            }

            System.out.println("\n=== SELECTED ARTIST ===");
            System.out.println("Artist ID: " + selectedArtist.getId());
            System.out.println("Current Name: " + selectedArtist.getName());

            System.out.println("\n0. Back");
            System.out.print("Enter new artist name: ");

            String newName = scanner.nextLine();

            if (newName.trim().equals("0")) {
                //System.out.println("Returning to Artist Management...");
                System.out.println("Returning to Main Menu...");
                return;
            }

            boolean updated =
                    artistService.updateArtist(id, newName);

            if (updated) {

                System.out.println("\nArtist updated successfully!");
                System.out.println("Previous Name: " + selectedArtist.getName());
                System.out.println("Updated Name: " + newName.trim());

                displayAllArtists();
                return;

            } else {

                System.out.println(
                        "Update unsuccessful. Please try again."
                );
            }
        }
    }

    public void promptDeleteArtist() {

        while (true) {

            List<Artist> artists =
                    artistService.getAllActiveArtists();

            displayAllArtists(artists);

            if (artists.isEmpty()) {
                return;
            }

            displayBackOption();

            Integer id = promptForArtistId(
                    "Enter Artist ID to delete: "
            );

            if (id == null) {
                //System.out.println("Returning to Artist Management...");
                System.out.println("Returning to Main Menu...");
                return;
            }

            Artist selectedArtist = findArtistById(artists, id);

            if (selectedArtist == null) {
                System.out.println("Artist not found. Please try again.");
                continue;
            }

            boolean confirmed = confirmAction(
                    "Permanently delete '" + selectedArtist.getName()
                            + "' (ID: " + id + ")?"
            );

            if (!confirmed) {
                System.out.println("Deletion cancelled.");
                return;
            }

            boolean deleted = artistService.deleteArtist(id);

            if (deleted) {

                System.out.println("Artist deleted successfully!");

                displayAllArtists();
                return;

            } else {

                System.out.println(
                        "Unable to delete artist. Please try again."
                );
            }
        }
    }

    public void promptArchiveArtist() {

        while (true) {

            List<Artist> artists =
                    artistService.getAllActiveArtists();

            displayAllArtists(artists);

            if (artists.isEmpty()) {
                return;
            }

            displayBackOption();

            Integer id = promptForArtistId(
                    "Enter Artist ID to archive: "
            );

            if (id == null) {
                //System.out.println("Returning to Artist Management...");
                System.out.println("Returning to Main Menu...");
                return;
            }

            Artist selectedArtist = findArtistById(artists, id);

            if (selectedArtist == null) {
                System.out.println("Artist not found. Please try again.");
                continue;
            }

            boolean confirmed = confirmAction(
                    "Archive '" + selectedArtist.getName()
                            + "' (ID: " + id + ")?"
            );

            if (!confirmed) {
                System.out.println("Archiving cancelled.");
                return;
            }

            boolean archived = artistService.archiveArtist(id);

            if (archived) {

                System.out.println("Artist archived successfully!");

                displayAllArtists();
                displayArchivedArtists();

                return;

            } else {

                System.out.println(
                        "Unable to archive artist. Please try again."
                );
            }
        }
    }

    public void promptSearchArtists() {

        while (true) {

            displayBackOption();

            System.out.print("Enter Artist Name or Keyword: ");

            String keyword = scanner.nextLine();

            if (keyword.trim().equals("0")) {
                //System.out.println("Returning to Artist Management...");
                System.out.println("Returning to Main Menu...");
                return;
            }

            List<Artist> artists =
                    artistService.searchArtists(keyword);

            System.out.println("\n=== ARTIST SEARCH RESULTS ===");

            if (artists.isEmpty()) {

                System.out.println("No matching artists found.");
                System.out.println("Please try another keyword.");

                continue;
            }

            System.out.printf("%-5s %-30s%n",
                    "ID", "Artist Name");

            for (Artist artist : artists) {

                System.out.printf("%-5d %-30s%n",
                        artist.getId(),
                        artist.getName());
            }

            return;
        }
    }

    private Artist findArtistById(List<Artist> artists, int id) {

        for (Artist artist : artists) {

            if (artist.getId() == id) {
                return artist;
            }
        }

        return null;
    }

    //public void run() {
    private void runArtistManagement(){

        boolean running = true;

        while (running) {

            System.out.println("\n=== ARTIST MANAGEMENT ===");
            System.out.println("1. View Active Artists");
            System.out.println("2. Create Artist");
            System.out.println("3. Update Artist");
            System.out.println("4. Delete Artist");
            System.out.println("5. Archive Artist");
            System.out.println("6. View Archived Artists");
            System.out.println("7. Restore Artist");
            System.out.println("8. Search Artists");
            System.out.println("0. Exit");

            System.out.print("\nChoose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    displayAllArtists();
                    break;

                case "2":
                    promptCreateArtist();
                    break;

                case "3":
                    promptUpdateArtist();
                    break;

                case "4":
                    promptDeleteArtist();
                    break;

                case "5":
                    promptArchiveArtist();
                    break;

                case "6":
                    displayArchivedArtists();
                    break;

                case "7":
                    promptRestoreArtist();
                    break;

                case "8":
                    promptSearchArtists();
                    break;

                case "0":
                    running = false;
                    //System.out.println("Exiting Artist Management...");
                    System.out.println("Returning to Main Menu...");
                    break;

                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private void displayBackOption() {
        System.out.println("\n0. Back");
    }

    private Integer promptForArtistId(String message) {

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
                        "Invalid input. Enter a numeric ID or 0 to go back."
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

            System.out.println("Invalid choice. Please enter Y, N, or 0.");
        }
    }

    public void run() {

        while (true) {
            System.out.println("\n================================");
            System.out.println("       RECORDING STUDIO APP");
            System.out.println("================================");
            System.out.println("1. Artist Management");
            System.out.println("2. Album Management");
            System.out.println("3. User Management");
            System.out.println("4. Song Management");
            System.out.println("5. Playlist Management");
            System.out.println("0. Exit Application");
            System.out.println("================================");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    runArtistManagement();
                    break;

                case "2":
                    albumView.run();
                    break;

                case "3":
                    userView.run();
                    break;

                case "4":
                    songView.handleMenu();
                    break;

                case "5":
                    playlistView.handleMenu();
                    break;

                case "0":
                    System.out.println("Exiting Recording Studio App...");
                    return;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}