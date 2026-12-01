package com.joysistvi.recordingapp;

import com.joysistvi.recordingapp.config.DbConnection;

import com.joysistvi.recordingapp.repository.ArtistRepository;
import com.joysistvi.recordingapp.repository.ArtistRepositoryImpl;
import com.joysistvi.recordingapp.repository.AlbumRepository;
import com.joysistvi.recordingapp.repository.AlbumRepositoryImpl;

import com.joysistvi.recordingapp.service.ArtistService;
import com.joysistvi.recordingapp.service.ArtistServiceImpl;
import com.joysistvi.recordingapp.service.AlbumService;
import com.joysistvi.recordingapp.service.AlbumServiceImpl;

import com.joysistvi.recordingapp.view.ArtistView;
import com.joysistvi.recordingapp.view.AlbumView;

public class App {

    public static void main(String[] args) {

        // Database configuration
        DbConnection dbConnection = new DbConnection();

        // Repository layer
        ArtistRepository artistRepository =
                new ArtistRepositoryImpl(dbConnection);

        AlbumRepository albumRepository =
                new AlbumRepositoryImpl(dbConnection);

        // Service layer
        ArtistService artistService =
                new ArtistServiceImpl(artistRepository);

        AlbumService albumService =
                new AlbumServiceImpl(
                        albumRepository,
                        artistRepository
                );

        // Presentation layer
        AlbumView albumView =
                new AlbumView(
                        albumService,
                        artistService
                );

        ArtistView artistView =
                new ArtistView(
                        artistService,
                        albumView
                );

        // Launch application
        artistView.run();
    }
}