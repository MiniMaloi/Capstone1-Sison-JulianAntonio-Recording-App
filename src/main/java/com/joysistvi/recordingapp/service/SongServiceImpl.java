
package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.model.Album;

import com.joysistvi.recordingapp.repository.SongRepository;
import com.joysistvi.recordingapp.repository.AlbumRepository;
import java.util.Collections;
import java.util.List;

public class SongServiceImpl implements SongService {

    private final SongRepository songRepository;
    private final AlbumRepository albumRepository;
    private static final int MAX_TITLE_LENGTH = 150;
    private static final int MAX_GENRE_LENGTH = 50;
    private static final int MAX_LENGTH_FIELD_SIZE = 10;

    public SongServiceImpl(
            SongRepository songRepository,
            AlbumRepository albumRepository) {

        this.songRepository = songRepository;
        this.albumRepository = albumRepository;
    }

    @Override
    public List<Song> getAllActiveSongs() {
        return songRepository.findAllActive();
    }

    @Override
    public List<Song> getAllArchivedSongs() {
        return songRepository.findAllArchived();
    }

    @Override
    public boolean createSong(String title, String genre, String length, int albumId) {
        if (!isValidText(title, MAX_TITLE_LENGTH)) {
            System.out.println(
                    "Validation Error: Song title is required and must not exceed 150 characters."
            );
            return false;
        }

        if (!isValidText(genre, MAX_GENRE_LENGTH)) {
            System.out.println(
                    "Validation Error: Song genre is required and must not exceed 50 characters."
            );
            return false;
        }

        if (!isValidLength(length)) {
            System.out.println(
                    "Validation Error: Song length must use minutes:seconds format, with seconds from 00 to 59."
            );
            return false;
        }

        if (albumId <= 0) {
            System.out.println(
                    "Validation Error: Album ID must be greater than 0."
            );
            return false;
        }

        if (!isActiveAlbum(albumId)) {
            System.out.println(
                    "Validation Error: Album does not exist or is archived."
            );
            return false;
        }

        Song song = new Song(
                title.trim(),
                genre.trim(),
                length.trim(),
                albumId
        );

        return songRepository.save(song) > 0;
    }

    @Override
    public boolean updateSong(int id, String title, String genre, String length, int albumId) {
        if (id <= 0) {
            System.out.println(
                    "Validation Error: Song ID must be greater than 0."
            );
            return false;
        }

        if (!isValidText(title, MAX_TITLE_LENGTH)) {
            System.out.println(
                    "Validation Error: Song title is required and must not exceed 150 characters."
            );
            return false;
        }

        if (!isValidText(genre, MAX_GENRE_LENGTH)) {
            System.out.println(
                    "Validation Error: Song genre is required and must not exceed 50 characters."
            );
            return false;
        }

        if (!isValidLength(length)) {
            System.out.println(
                    "Validation Error: Song length must use minutes:seconds format, with seconds from 00 to 59."
            );
            return false;
        }

        if (albumId <= 0) {
            System.out.println(
                    "Validation Error: Album ID must be greater than 0."
            );
            return false;
        }

        if (!isActiveSong(id)) {
            System.out.println(
                    "Validation Error: Song does not exist or is archived."
            );
            return false;
        }

        if (!isActiveAlbum(albumId)) {
            System.out.println(
                    "Validation Error: Album does not exist or is archived."
            );
            return false;
        }

        Song song = new Song(
                title.trim(),
                genre.trim(),
                length.trim(),
                albumId
        );

        song.setId(id);

        return songRepository.update(song) > 0;
    }

    @Override
    public boolean deleteSong(int id) {
        if (id <= 0) {
            System.out.println(
                    "Validation Error: Song ID must be greater than 0.");
            return false;
        }

        if (!isActiveSong(id)) {
            System.out.println(
                    "Validation Error: Song does not exist or is archived."
            );
            return false;
        }

        return songRepository.deleteById(id) > 0;
    }

    @Override
    public boolean archiveSong(int id) {
        if (id <= 0) {
            System.out.println(
                    "Validation Error: Song ID must be greater than 0.");
            return false;
        }

        if (!isActiveSong(id)) {
            System.out.println(
                    "Validation Error: Song does not exist or is archived."
            );
            return false;
        }

        return songRepository.archiveById(id) > 0;
    }

    @Override
    public boolean restoreSong(int id) {
        if (id <= 0) {
            System.out.println(
                    "Validation Error: Song ID must be greater than 0.");
            return false;
        }

        if (!isArchivedSong(id)) {
            System.out.println(
                    "Validation Error: Archived song was not found."
            );
            return false;
        }

        return songRepository.restoreById(id) > 0;
    }

    @Override
    public List<Song> searchSongs(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println(
                    "Validation Error: Song search keyword is required."
            );
            return Collections.emptyList();
        }
        return songRepository.searchByTitle(keyword.trim());
    }

    private boolean isValidLength(String length) {
        if (length == null || length.trim().isEmpty()) {
            return false;
        }

        length = length.trim();
        if (length.length() > MAX_LENGTH_FIELD_SIZE) {
            return false;
        }

        int colonIndex = length.indexOf(':');

        if (colonIndex <= 0 || colonIndex != length.lastIndexOf(':')) {
            return false;
        }

        String minutes = length.substring(0, colonIndex);
        String seconds = length.substring(colonIndex + 1);

        if (minutes.length() > 3
                || minutes.isEmpty()
                || seconds.length() != 2) {
            return false;
        }

        for (int i = 0; i < minutes.length(); i++) {
            if (minutes.charAt(i) < '0' || minutes.charAt(i) > '9') {
                return false;
            }
        }

        for (int i = 0; i < seconds.length(); i++) {
            if (seconds.charAt(i) < '0' || seconds.charAt(i) > '9') {
                return false;
            }
        }

        int secondsValue = Integer.parseInt(seconds);
        int minutesValue = Integer.parseInt(minutes);

        if (secondsValue > 59) {
            return false;
        }

        return minutesValue > 0 || secondsValue > 0;
    }

    private boolean isActiveAlbum(int albumId) {
        List<Album> albums = albumRepository.findAllActive();

        for (Album album : albums) {
            if (album.getId() == albumId) {
                return true;
            }
        }

        return false;
    }

    private boolean isActiveSong(int songId) {

        List<Song> songs = songRepository.findAllActive();

        for (Song song : songs) {
            if (song.getId() == songId) {
                return true;
            }
        }

        return false;
    }

    private boolean isArchivedSong(int songId) {

        List<Song> songs = songRepository.findAllArchived();

        for (Song song : songs) {
            if (song.getId() == songId) {
                return true;
            }
        }

        return false;
    }

    private boolean isValidText(String value, int maxLength) {
        return value != null
                && !value.trim().isEmpty()
                && value.trim().length() <= maxLength;
    }
}
