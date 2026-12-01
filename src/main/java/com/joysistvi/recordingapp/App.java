
package com.joysistvi.recordingapp;

import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.repository.ArtistRepository;
import com.joysistvi.recordingapp.repository.ArtistRepositoryImpl;
import com.joysistvi.recordingapp.service.ArtistService;
import com.joysistvi.recordingapp.service.ArtistServiceImpl;
import com.joysistvi.recordingapp.view.ArtistView;

public class App {

    public static void main(String[] args) {

        // Database configuration
        DbConnection dbConnection = new DbConnection();

        // Repository layer
        ArtistRepository artistRepository =
                new ArtistRepositoryImpl(dbConnection);

        // Service layer
        ArtistService artistService =
                new ArtistServiceImpl(artistRepository);

        // Presentation layer
        ArtistView artistView =
                new ArtistView(artistService);

        System.out.println("=== RECORDING STUDIO APP ===");

        // Test Read
        artistView.displayAllArtists();

        // Test Create
        artistView.promptCreateArtist();

        // Verify Create
        artistView.displayAllArtists();
    }
}