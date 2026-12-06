
package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.model.User;
import com.joysistvi.recordingapp.repository.PlaylistRepository;
import com.joysistvi.recordingapp.repository.UserRepository;

import java.util.Collections;
import java.util.List;

public class PlaylistServiceImpl implements PlaylistService {

    private final PlaylistRepository playlistRepository;
    private final UserRepository userRepository;

    public PlaylistServiceImpl(
            PlaylistRepository playlistRepository,
            UserRepository userRepository) {

        this.playlistRepository = playlistRepository;
        this.userRepository = userRepository;
    }

    // Retrieve all active playlists
    @Override
    public List<Playlist> getAllActivePlaylists() {
        return playlistRepository.findAllActive();
    }

    // Retrieve all archived playlists
    @Override
    public List<Playlist> getAllArchivedPlaylists() {
        return playlistRepository.findAllArchived();
    }

    // Create a new playlist
    @Override
    public boolean createPlaylist(String name, int userId) {

        if (!isValidName(name)) {
            System.out.println(
                    "Validation Error: Playlist name is required and must not exceed 100 characters."
            );
            return false;
        }

        if (userId <= 0) {
            System.out.println(
                    "Validation Error: User ID must be greater than 0."
            );
            return false;
        }

        if (!isActiveUser(userId)) {
            System.out.println(
                    "Validation Error: Playlist owner does not exist or is archived."
            );
            return false;
        }

        Playlist playlist = new Playlist(name.trim(), userId);

        return playlistRepository.save(playlist);
    }

    // Update an existing playlist
    @Override
    public boolean updatePlaylist(int id, String name, int userId) {

        if (id <= 0) {
            System.out.println(
                    "Validation Error: Playlist ID must be greater than 0."
            );
            return false;
        }

        if (!isValidName(name)) {
            System.out.println(
                    "Validation Error: Playlist name is required and must not exceed 100 characters."
            );
            return false;
        }

        if (userId <= 0) {
            System.out.println(
                    "Validation Error: User ID must be greater than 0."
            );
            return false;
        }

        if (!isActiveUser(userId)) {
            System.out.println(
                    "Validation Error: Playlist owner does not exist or is archived."
            );
            return false;
        }

        Playlist playlist = new Playlist();
        playlist.setId(id);
        playlist.setName(name.trim());
        playlist.setUserId(userId);

        return playlistRepository.update(playlist);
    }

    // Permanently delete a playlist
    @Override
    public boolean deletePlaylist(int id) {

        if (id <= 0) {
            System.out.println(
                    "Validation Error: Playlist ID must be greater than 0."
            );
            return false;
        }

        return playlistRepository.deleteById(id);
    }

    // Archive an active playlist
    @Override
    public boolean archivePlaylist(int id) {

        if (id <= 0) {
            System.out.println(
                    "Validation Error: Playlist ID must be greater than 0."
            );
            return false;
        }

        return playlistRepository.archiveById(id);
    }

    // Restore an archived playlist
    @Override
    public boolean restorePlaylist(int id) {

        if (id <= 0) {
            System.out.println(
                    "Validation Error: Playlist ID must be greater than 0."
            );
            return false;
        }

        return playlistRepository.restoreById(id);
    }

    // Search active playlists by name
    @Override
    public List<Playlist> searchPlaylists(String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println(
                    "Validation Error: Playlist search keyword is required."
            );
            return Collections.emptyList();
        }

        return playlistRepository.searchByName(keyword.trim());
    }

    // Validate playlist name
    private boolean isValidName(String name) {

        return name != null
                && !name.trim().isEmpty()
                && name.trim().length() <= 100;
    }

    // Validate that the playlist owner exists and is active
    private boolean isActiveUser(int userId) {

        if (userId <= 0) {
            return false;
        }

        User user = userRepository.findById(userId);

        return user != null && !user.isArchived();
    }
}
