
package com.joysistvi.recordingapp.view;

import com.joysistvi.recordingapp.service.PlaylistService;
import com.joysistvi.recordingapp.model.Playlist;
import java.util.List;

import java.util.Scanner;

public class PlaylistView {

    private final PlaylistService playlistService;
    private final Scanner scanner;

    public PlaylistView(PlaylistService playlistService, Scanner scanner) {
        this.playlistService = playlistService;
        this.scanner = scanner;
    }


    public void handleMenu() {

        boolean isRunning = true;

        while (isRunning) {

            System.out.println("\n========== PLAYLIST MANAGEMENT ==========");
            System.out.println("1. View Active Playlists");
            System.out.println("2. Create Playlist");
            System.out.println("3. Update Playlist");
            System.out.println("4. Search Playlists");
            System.out.println("5. Archive Playlist");
            System.out.println("6. Restore Playlist");
            System.out.println("7. Delete Playlist");
            System.out.println("0. Back");
            System.out.println("=========================================");

            int choice = promptForInt("Enter your choice: ");

            switch (choice) {

                case 1:
                    displayActivePlaylists();
                    break;

                case 2:
                    createPlaylist();
                    break;

                case 3:
                    updatePlaylist();
                    break;

                case 4:
                    searchPlaylists();
                    break;

                case 5:
                    archivePlaylist();
                    break;

                case 6:
                    restorePlaylist();
                    break;

                case 7:
                    deletePlaylist();
                    break;

                case 0:
                    isRunning = false;
                    System.out.println("Returning to Main Menu...");
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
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
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }

    private boolean displayActivePlaylists() {
        List<Playlist> playlists =
                playlistService.getAllActivePlaylists();

        if (playlists.isEmpty()) {
            System.out.println("\nNo active playlists found.");
            return false;
        }

        System.out.println("\n============================== ACTIVE PLAYLISTS ==============================");

        System.out.printf("%-5s | %-30s | %-29s | %-20s%n",
                "ID", "PLAYLIST NAME", "DATE CREATED", "OWNER");

        System.out.println("-------------------------------------------------------------------------------");

        for (Playlist playlist : playlists) {

            String dateCreated = playlist.getDateCreated() != null
                    ? playlist.getDateCreated().toString()
                    : "N/A";

            String username = playlist.getUsername() != null
                    ? playlist.getUsername()
                    : "Unknown";

            System.out.printf("%-5d | %-30.30s | %-29.29s | %-20.20s%n",
                    playlist.getId(),
                    playlist.getName(),
                    dateCreated,
                    username);
        }

        System.out.println("-------------------------------------------------------------------------------");

        return true;
    }

    private void createPlaylist() {
        System.out.println("\n========== CREATE PLAYLIST ==========");

        System.out.print("Enter playlist name: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Playlist name cannot be empty.");
            return;
        }

        if (name.length() > 100) {
            System.out.println("Playlist name cannot exceed 100 characters.");
            return;
        }

        System.out.print("Enter owner User ID: ");
        String userInput = scanner.nextLine().trim();

        int userId;

        try {
            userId = Integer.parseInt(userInput);
        } catch (NumberFormatException e) {
            System.out.println("Invalid User ID. Please enter a number.");
            return;
        }

        boolean isCreated = playlistService.createPlaylist(name, userId);

        if (isCreated) {
            System.out.println("Playlist created successfully!");
        } else {
            System.out.println("Unable to create playlist.");
            System.out.println("Verify the User ID and ensure the account is active.");
        }
    }


    private void updatePlaylist() {
        System.out.println("\n========== UPDATE PLAYLIST ==========");

        if (!displayActivePlaylists()) {
            return;
        }

        System.out.print("\nEnter Playlist ID to update: ");
        String idInput = scanner.nextLine().trim();

        int id;

        try {
            id = Integer.parseInt(idInput);
        } catch (NumberFormatException e) {
            System.out.println("Invalid Playlist ID. Please enter a number.");
            return;
        }

        if (id <= 0) {
            System.out.println("Playlist ID must be greater than zero.");
            return;
        }

        System.out.print("Enter new playlist name: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Playlist name cannot be empty.");
            return;
        }

        if (name.length() > 100) {
            System.out.println("Playlist name cannot exceed 100 characters.");
            return;
        }

        System.out.print("Enter new owner User ID: ");
        String userInput = scanner.nextLine().trim();

        int userId;

        try {
            userId = Integer.parseInt(userInput);
        } catch (NumberFormatException e) {
            System.out.println("Invalid User ID. Please enter a number.");
            return;
        }

        boolean isUpdated =
                playlistService.updatePlaylist(id, name, userId);

        if (isUpdated) {
            System.out.println("\nPlaylist updated successfully!");
        } else {
            System.out.println("\nUnable to update playlist.");
            System.out.println("Verify the Playlist ID and owner User ID.");
        }
    }

    private void searchPlaylists() {
        System.out.println("\n========== SEARCH PLAYLISTS ==========");

        System.out.print("Enter playlist name to search: ");
        String keyword = scanner.nextLine().trim();

        if (keyword.isEmpty()) {
            System.out.println("Search keyword cannot be empty.");
            return;
        }

        List<Playlist> playlists =
                playlistService.searchPlaylists(keyword);

        if (playlists.isEmpty()) {
            System.out.println("No matching playlists found.");
            return;
        }

        System.out.println("\n============================== SEARCH RESULTS ==============================");

        System.out.printf("%-5s | %-30s | %-29s | %-20s%n",
                "ID", "PLAYLIST NAME", "DATE CREATED", "OWNER");

        System.out.println("-------------------------------------------------------------------------------");

        for (Playlist playlist : playlists) {

            String dateCreated = playlist.getDateCreated() != null
                    ? playlist.getDateCreated().toString()
                    : "N/A";

            String username = playlist.getUsername() != null
                    ? playlist.getUsername()
                    : "Unknown";

            System.out.printf("%-5d | %-30.30s | %-29.29s | %-20.20s%n",
                    playlist.getId(),
                    playlist.getName(),
                    dateCreated,
                    username);
        }

        System.out.println("-------------------------------------------------------------------------------");
    }

    private void archivePlaylist() {
        System.out.println("\n========== ARCHIVE PLAYLIST ==========");

        if (!displayActivePlaylists()) {
            return;
        }

        System.out.print("\nEnter Playlist ID to archive: ");
        String idInput = scanner.nextLine().trim();

        int id;

        try {
            id = Integer.parseInt(idInput);
        } catch (NumberFormatException e) {
            System.out.println("Invalid Playlist ID. Please enter a number.");
            return;
        }

        if (id <= 0) {
            System.out.println("Playlist ID must be greater than zero.");
            return;
        }

        boolean isArchived = playlistService.archivePlaylist(id);

        if (isArchived) {
            System.out.println("\nPlaylist archived successfully!");
        } else {
            System.out.println("\nUnable to archive playlist.");
            System.out.println("Verify that the Playlist ID exists and is active.");
        }
    }

    private boolean displayArchivedPlaylists() {
        List<Playlist> playlists =
                playlistService.getAllArchivedPlaylists();

        if (playlists.isEmpty()) {
            System.out.println("\nNo archived playlists found.");
            return false;
        }

        System.out.println("\n============================== ARCHIVED PLAYLISTS ==============================");

        System.out.printf("%-5s | %-30s | %-29s | %-20s%n",
                "ID", "PLAYLIST NAME", "DATE CREATED", "OWNER");

        System.out.println("-------------------------------------------------------------------------------");

        for (Playlist playlist : playlists) {

            String dateCreated = playlist.getDateCreated() != null
                    ? playlist.getDateCreated().toString()
                    : "N/A";

            String username = playlist.getUsername() != null
                    ? playlist.getUsername()
                    : "Unknown";

            System.out.printf("%-5d | %-30.30s | %-29.29s | %-20.20s%n",
                    playlist.getId(),
                    playlist.getName(),
                    dateCreated,
                    username);
        }

        System.out.println("-------------------------------------------------------------------------------");

        return true;
    }

    private void restorePlaylist() {
        System.out.println("\n========== RESTORE PLAYLIST ==========");

        if (!displayArchivedPlaylists()) {
            return;
        }

        System.out.print("\nEnter Playlist ID to restore: ");
        String idInput = scanner.nextLine().trim();

        int id;

        try {
            id = Integer.parseInt(idInput);
        } catch (NumberFormatException e) {
            System.out.println("Invalid Playlist ID. Please enter a number.");
            return;
        }

        if (id <= 0) {
            System.out.println("Playlist ID must be greater than zero.");
            return;
        }

        boolean isRestored = playlistService.restorePlaylist(id);

        if (isRestored) {
            System.out.println("\nPlaylist restored successfully!");
        } else {
            System.out.println("\nUnable to restore playlist.");
            System.out.println("Verify that the Playlist ID exists and is archived.");
        }
    }

    private void deletePlaylist() {
        System.out.println("\n========== DELETE PLAYLIST ==========");
        System.out.println("WARNING: This permanently deletes a playlist.");

        boolean hasActive = displayActivePlaylists();

        boolean hasArchived = displayArchivedPlaylists();

        if (!hasActive && !hasArchived) {
            System.out.println("No playlists available for deletion.");
            return;
        }

        System.out.print("\nEnter Playlist ID to delete: ");
        String idInput = scanner.nextLine().trim();

        int id;

        try {
            id = Integer.parseInt(idInput);
        } catch (NumberFormatException e) {
            System.out.println("Invalid Playlist ID. Please enter a number.");
            return;
        }

        if (id <= 0) {
            System.out.println("Playlist ID must be greater than zero.");
            return;
        }

        System.out.print("Are you sure you want to permanently delete this playlist? (Y/N): ");
        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Playlist deletion cancelled.");
            return;
        }

        boolean isDeleted = playlistService.deletePlaylist(id);

        if (isDeleted) {
            System.out.println("\nPlaylist permanently deleted!");
        } else {
            System.out.println("\nUnable to delete playlist.");
            System.out.println("The playlist may not exist or may have associated songs.");
        }
    }
}
