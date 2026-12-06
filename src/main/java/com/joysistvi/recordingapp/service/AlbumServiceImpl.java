package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.Album;
import com.joysistvi.recordingapp.repository.AlbumRepository;
import com.joysistvi.recordingapp.repository.ArtistRepository;
import com.joysistvi.recordingapp.model.Artist;

import java.util.List;

public class AlbumServiceImpl implements AlbumService {

    private final AlbumRepository albumRepository;
    private final ArtistRepository artistRepository;
    private static final int MAX_ALBUM_NAME_LENGTH = 100;

    public AlbumServiceImpl(
            AlbumRepository albumRepository,
            ArtistRepository artistRepository) {

        this.albumRepository = albumRepository;
        this.artistRepository = artistRepository;
    }

    @Override
    public List<Album> getAllActiveAlbums() {

        return albumRepository.findAllActive();

    }

    @Override
    public List<Album> getAllArchivedAlbums() {

        return albumRepository.findAllArchived();

    }


    @Override
    public boolean createAlbum(String name, int year, int artistId) {
        // Guard Clause
        if (!isValidName(name)) {
            System.out.println(
                    "Validation Error: Album name is required and must not exceed 100 characters."
            );
            return false;
        }

        if (!isValidYear(year)) {
            System.out.println(
                    "Validation Error: Release year must be between 1900 and 2100."
            );
            return false;
        }

        if (artistId <= 0) {
            System.out.println(
                    "Validation Error: Invalid Artist ID."
            );
            return false;
        }

        if (!isActiveArtist(artistId)) {
            System.out.println(
                    "Validation Error: Artist does not exist or is archived."
            );
            return false;
        }

        Album album = new Album(
                name.trim(),
                year,
                artistId
        );

        int rowsAffected = albumRepository.save(album);

        return rowsAffected > 0;
    }


    @Override
    public boolean updateAlbum(int id, String name, int year, int artistId) {
        // Guard Clause
        if (id <= 0) {
            System.out.println(
                    "Validation Error: Invalid Album ID."
            );
            return false;
        }

        if (!isValidName(name)) {
            System.out.println(
                    "Validation Error: Album name is required and must not exceed 100 characters."
            );
            return false;
        }

        if (year < 1900 || year > 2100) {
            System.out.println(
                    "Validation Error: Release year must be between 1900 and 2100."
            );
            return false;
        }

        if (artistId <= 0) {
            System.out.println(
                    "Validation Error: Invalid Artist ID."
            );
            return false;
        }

        if (!isActiveArtist(artistId)) {
            System.out.println(
                    "Validation Error: Artist does not exist or is archived."
            );
            return false;
        }

        Album album = new Album();

        album.setId(id);
        album.setName(name.trim());
        album.setYear(year);
        album.setArtistId(artistId);

        int rowsAffected = albumRepository.update(album);

        return rowsAffected > 0;
    }


    @Override
    public boolean deleteAlbum(int id) {
        // Guard Clause
        if(id <= 0) {
            System.out.println(
                    "Validation Error: Invalid Album ID."
            );
            return false;
        }

        int rowsAffected = albumRepository.deleteById(id);

        return rowsAffected > 0;
    }

    @Override
    public boolean archiveAlbum(int id) {
        // Guard Clause
        if(id <= 0) {
            System.out.println(
                    "Validation Error: Invalid Album ID."
            );
            return false;
        }

        int rowsAffected = albumRepository.archiveById(id);

        return rowsAffected > 0;
    }

    @Override
    public boolean restoreAlbum(int id) {
        // Guard Clause
        if(id <= 0) {
            System.out.println(
                    "Validation Error: Invalid Album ID."
            );
            return false;
        }

        int rowsAffected = albumRepository.restoreById(id);

        return rowsAffected > 0;
    }

    @Override
    public List<Album> searchAlbums(String keyword) {

        // Guard Clause
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println(
                    "Validation Error: Album search keyword is required."
            );
            return java.util.Collections.emptyList();
        }

        return albumRepository.searchByName(keyword.trim());
    }

    private boolean isActiveArtist(int artistId) {

        List<Artist> artists = artistRepository.findAllActive();

        for (Artist artist : artists) {

            if (artist.getId() == artistId) {
                return true;
            }
        }

        return false;
    }

    private boolean isValidName(String name) {
        return name != null
                && !name.trim().isEmpty()
                && name.trim().length() <= MAX_ALBUM_NAME_LENGTH;
    }

    private boolean isValidYear(int year) {
        return year >= 1900 && year <= 2100;
    }
}
