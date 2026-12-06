package com.joysistvi.recordingapp.view;

import com.joysistvi.recordingapp.service.SongService;
import com.joysistvi.recordingapp.service.AlbumService;
import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.model.Album;
import java.util.List;

import java.util.Scanner;

public class SongView {

    private final SongService songService;
    private final AlbumService albumService;
    private final Scanner scanner;

    public SongView(
            SongService songService,
            AlbumService albumService,
            Scanner scanner) {

        this.songService = songService;
        this.albumService = albumService;
        this.scanner = scanner;
    }


    public void handleMenu() {

        while (true) {

            System.out.println("\n===== SONG MANAGEMENT =====");
            System.out.println("1. View Active Songs");
            System.out.println("2. Create Song");
            System.out.println("3. Update Song");
            System.out.println("4. Search Songs");
            System.out.println("5. Archive Song");
            System.out.println("6. Restore Song");
            System.out.println("7. Delete Song");
            System.out.println("0. Back");

            int choice = promptForInt("Choose an option: ");

            switch (choice) {

                case 1:
                    displayAllSongs();
                    break;

                case 2:
                    addSong();
                    break;

                case 3:
                    updateSong();
                    break;

                case 4:
                    searchSong();
                    break;

                case 5:
                    archiveSong();
                    break;

                case 6:
                    restoreSong();
                    break;

                case 7:
                    deleteSong();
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

    private boolean displayAllSongs() {

        List<Song> songs = songService.getAllActiveSongs();

        if (songs.isEmpty()) {
            System.out.println("No active songs found.");
            return false;
        }

        System.out.println("\n==================== SONG LIST ====================");

        System.out.printf(
                "%-5s %-25s %-15s %-10s %-25s%n",
                "ID", "TITLE", "GENRE", "LENGTH", "ALBUM"
        );

        System.out.println("--------------------------------------------------------------------------------");

        for (Song song : songs) {

            System.out.printf(
                    "%-5d %-25.25s %-15.15s %-10.10s %-25.25s%n",
                    song.getId(),
                    song.getTitle(),
                    song.getGenre(),
                    song.getLength(),
                    song.getAlbumName()
            );
        }

        System.out.println("--------------------------------------------------------------------------------");

        return true;
    }

    private boolean displayArchivedSongs() {

        List<Song> songs = songService.getAllArchivedSongs();

        if (songs.isEmpty()) {
            System.out.println("No archived songs found.");
            return false;
        }

        System.out.println("\n==================== ARCHIVED SONGS ====================");

        System.out.printf(
                "%-5s %-25s %-15s %-10s %-25s%n",
                "ID", "TITLE", "GENRE", "LENGTH", "ALBUM"
        );

        System.out.println("--------------------------------------------------------------------------------");

        for (Song song : songs) {

            System.out.printf(
                    "%-5d %-25.25s %-15.15s %-10.10s %-25.25s%n",
                    song.getId(),
                    song.getTitle(),
                    song.getGenre(),
                    song.getLength(),
                    song.getAlbumName()
            );
        }

        System.out.println("--------------------------------------------------------------------------------");

        return true;
    }

    private void addSong() {
        List<Album> albums = albumService.getAllActiveAlbums();

        if (albums.isEmpty()) {
            System.out.println("No active albums available. Create an album first.");
            return;
        }

        System.out.println("\n========== AVAILABLE ALBUMS ==========");
        System.out.printf("%-5s %-30s %-10s%n", "ID", "ALBUM NAME", "YEAR");

        for (Album album : albums) {
            System.out.printf(
                    "%-5d %-30.30s %-10d%n",
                    album.getId(),
                    album.getName(),
                    album.getYear()
            );
        }

        System.out.println("======================================");

        System.out.print("Enter Album ID: ");
        String albumInput = scanner.nextLine();

        int albumId;

        try {
            albumId = Integer.parseInt(albumInput.trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid album ID.");
            return;
        }

        boolean albumFound = false;

        for (Album album : albums) {
            if (album.getId() == albumId) {
                albumFound = true;
                break;
            }
        }

        if (!albumFound) {
            System.out.println("Selected album does not exist or is inactive.");
            return;
        }

        System.out.print("Enter Song Title: ");
        String title = scanner.nextLine();

        System.out.print("Enter Song Genre: ");
        String genre = scanner.nextLine();

        System.out.print("Enter Song Length (MM:SS): ");
        String length = scanner.nextLine();

        boolean success = songService.createSong(
                title,
                genre,
                length,
                albumId
        );

        if (success) {
            System.out.println("Song successfully added!");
        } else {
            System.out.println("Failed to add song. Please check your inputs.");
        }
    }

    private void updateSong() {
        if (!displayAllSongs()) {
            return;
        }

        System.out.print("\nEnter Song ID to update: ");
        String songInput = scanner.nextLine();

        int songId;

        try {
            songId = Integer.parseInt(songInput.trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid Song ID.");
            return;
        }

        boolean songFound = false;

        for (Song song : songService.getAllActiveSongs()) {
            if (song.getId() == songId) {
                songFound = true;
                break;
            }
        }

        if (!songFound) {
            System.out.println("Song not found. Please enter a valid active Song ID.");
            return;
        }

        List<Album> albums = albumService.getAllActiveAlbums();

        if (albums.isEmpty()) {
            System.out.println("No active albums available.");
            return;
        }

        System.out.println("\n========== AVAILABLE ALBUMS ==========");
        System.out.printf("%-5s %-30s %-10s%n", "ID", "ALBUM NAME", "YEAR");

        for (Album album : albums) {
            System.out.printf(
                    "%-5d %-30.30s %-10d%n",
                    album.getId(),
                    album.getName(),
                    album.getYear()
            );
        }

        System.out.println("======================================");

        System.out.print("Enter New Album ID: ");
        String albumInput = scanner.nextLine();

        int albumId;

        try {
            albumId = Integer.parseInt(albumInput.trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid Album ID.");
            return;
        }

        boolean albumFound = false;

        for (Album album : albums) {
            if (album.getId() == albumId) {
                albumFound = true;
                break;
            }
        }

        if (!albumFound) {
            System.out.println("Selected album does not exist or is inactive.");
            return;
        }

        System.out.print("Enter New Song Title: ");
        String title = scanner.nextLine();

        System.out.print("Enter New Song Genre: ");
        String genre = scanner.nextLine();

        System.out.print("Enter New Song Length (MM:SS): ");
        String length = scanner.nextLine();

        boolean success = songService.updateSong(
                songId,
                title,
                genre,
                length,
                albumId
        );

        if (success) {
            System.out.println("Song successfully updated!");
        } else {
            System.out.println("Failed to update song. Please check the Song ID and inputs.");
        }
    }

    private void deleteSong() {
        if (!displayAllSongs()) {
            return;
        }

        System.out.print("\nEnter Song ID to delete: ");
        String songInput = scanner.nextLine();

        int songId;

        try {
            songId = Integer.parseInt(songInput.trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid Song ID.");
            return;
        }

        System.out.println("\nWARNING: This action permanently deletes the song.");
        System.out.println("Songs assigned to playlists may be protected by database constraints.");

        System.out.print("Are you sure you want to delete this song? (Y/N): ");
        String confirmation = scanner.nextLine();

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Song deletion cancelled.");
            return;
        }

        boolean success = songService.deleteSong(songId);

        if (success) {
            System.out.println("Song successfully deleted!");
        } else {
            System.out.println("Failed to delete song.");
            System.out.println("The Song ID may be invalid, or the song may be assigned to a playlist.");
            System.out.println("Consider archiving the song instead.");
        }
    }

    private void archiveSong() {
        if (!displayAllSongs()) {
            return;
        }

        System.out.print("\nEnter Song ID to archive: ");
        String songInput = scanner.nextLine();

        int songId;

        try {
            songId = Integer.parseInt(songInput.trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid Song ID.");
            return;
        }

        System.out.print("Are you sure you want to archive this song? (Y/N): ");
        String confirmation = scanner.nextLine();

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Song archive cancelled.");
            return;
        }

        boolean success = songService.archiveSong(songId);

        if (success) {
            System.out.println("Song successfully archived!");
        } else {
            System.out.println("Failed to archive song. Please check the Song ID.");
        }
    }

    private void restoreSong() {
        if (!displayArchivedSongs()) {
            return;
        }

        System.out.print("\nEnter Song ID to restore: ");
        String songInput = scanner.nextLine();

        int songId;

        try {
            songId = Integer.parseInt(songInput.trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid Song ID.");
            return;
        }

        System.out.print("Are you sure you want to restore this song? (Y/N): ");
        String confirmation = scanner.nextLine();

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Song restore cancelled.");
            return;
        }

        boolean success = songService.restoreSong(songId);

        if (success) {
            System.out.println("Song successfully restored!");
        } else {
            System.out.println("Failed to restore song. Please check the Song ID.");
        }
    }

    private void searchSong() {
        System.out.println("\n===== SEARCH ACTIVE SONGS =====");

        System.out.print("Enter Song Title or Keyword: ");
        String keyword = scanner.nextLine();

        if (keyword.trim().isEmpty()) {
            System.out.println("Search keyword cannot be empty.");
            return;
        }

        List<Song> songs = songService.searchSongs(keyword);

        if (songs.isEmpty()) {
            System.out.println("No active songs found matching your search.");
            return;
        }

        System.out.println("\n==================== SEARCH RESULTS ====================");

        System.out.printf(
                "%-5s %-25s %-15s %-10s %-25s%n",
                "ID", "TITLE", "GENRE", "LENGTH", "ALBUM"
        );

        System.out.println("--------------------------------------------------------------------------------");

        for (Song song : songs) {
            System.out.printf(
                    "%-5d %-25.25s %-15.15s %-10.10s %-25.25s%n",
                    song.getId(),
                    song.getTitle(),
                    song.getGenre(),
                    song.getLength(),
                    song.getAlbumName()
            );
        }

        System.out.println("--------------------------------------------------------------------------------");
    }
}