package com.joysistvi.recordingapp;

import com.joysistvi.recordingapp.config.DbConnection;

import com.joysistvi.recordingapp.repository.ArtistRepository;
import com.joysistvi.recordingapp.repository.ArtistRepositoryImpl;
import com.joysistvi.recordingapp.repository.AlbumRepository;
import com.joysistvi.recordingapp.repository.AlbumRepositoryImpl;
import com.joysistvi.recordingapp.repository.UserRepository;
import com.joysistvi.recordingapp.repository.UserRepositoryImpl;

import com.joysistvi.recordingapp.service.ArtistService;
import com.joysistvi.recordingapp.service.ArtistServiceImpl;
import com.joysistvi.recordingapp.service.AlbumService;
import com.joysistvi.recordingapp.service.AlbumServiceImpl;
import com.joysistvi.recordingapp.service.UserService;
import com.joysistvi.recordingapp.service.UserServiceImpl;

import com.joysistvi.recordingapp.view.ArtistView;

public class App {

    public static void main(String[] args) {

        // Database configuration
        DbConnection dbConnection = new DbConnection();

        // Repository layer
        ArtistRepository artistRepository =
                new ArtistRepositoryImpl(dbConnection);

        AlbumRepository albumRepository =
                new AlbumRepositoryImpl(dbConnection);

        UserRepository userRepository =
                new UserRepositoryImpl(dbConnection);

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

        // Presentation layer
        // ArtistView coordinates the main menu and its child views.
        ArtistView artistView =
                new ArtistView(
                        artistService,
                        albumService,
                        userService
                );

        // Launch application
        artistView.run();
    }
}