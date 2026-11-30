
package com.joysistvi.recordingapp.main.App.view;

import com.joysistvi.recordingapp.main.App.model.Artist;
import com.joysistvi.recordingapp.main.App.service.ArtistService;

import java.util.List;
import java.util.Scanner;

public class ArtistView {

    private final ArtistService artistService;
    private final Scanner scanner = new Scanner(System.in);

    public ArtistView(ArtistService artistService) {
        this.artistService = artistService;
    }

    public void displayAllArtists() {

        List<Artist> artists =
                artistService.getAllActiveArtists();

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

        System.out.print("\nEnter Artist Name: ");

        String name = scanner.nextLine();

        boolean created = artistService.createArtist(name);

        if (created) {
            System.out.println("Artist created successfully!");
        }
    }
}
