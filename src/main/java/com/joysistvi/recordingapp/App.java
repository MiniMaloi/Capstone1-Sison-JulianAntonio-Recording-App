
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

// View imports
import com.joysistvi.recordingapp.view.ArtistView;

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
        // ArtistView coordinates the main menu and its child views.
        ArtistView artistView =
                new ArtistView(
                        artistService,
                        albumService,
                        userService,
                        songService,
                        playlistService
                );

        // Run application
        artistView.run();
    }
}
