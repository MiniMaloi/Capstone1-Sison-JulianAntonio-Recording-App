
package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.Artist;
import com.joysistvi.recordingapp.repository.ArtistRepository;

import java.util.Collections;
import java.util.List;

public class ArtistServiceImpl implements ArtistService {

    private final ArtistRepository artistRepository;
    private static final int MAX_ARTIST_NAME_LENGTH = 100;

    public ArtistServiceImpl(ArtistRepository artistRepository) {
        this.artistRepository = artistRepository;
    }

    @Override
    public List<Artist> getAllActiveArtists() {
        return artistRepository.findAllActive();
    }

    @Override
    public List<Artist> getAllArchivedArtists() {
        return artistRepository.findAllArchived();
    }

    @Override
    public boolean createArtist(String name) {

        if (!isValidName(name)) {
            System.out.println(
                    "Validation Error: Artist name is required and must not exceed 100 characters."
            );
            return false;
        }

        Artist artist = new Artist(name.trim());

        return artistRepository.save(artist) > 0;
    }

    @Override
    public boolean updateArtist(int id, String name) {

        if (id <= 0) {
            System.out.println(
                    "Validation Error: Artist ID must be greater than 0."
            );
            return false;
        }

        if (!isValidName(name)) {
            System.out.println(
                    "Validation Error: Artist name is required and must not exceed 100 characters."
            );
            return false;
        }

        Artist artist = new Artist();
        artist.setId(id);
        artist.setName(name.trim());

        return artistRepository.update(artist) > 0;
    }

    @Override
    public boolean deleteArtist(int id) {

        if (id <= 0) {
            System.out.println(
                    "Validation Error: Artist ID must be greater than 0."
            );
            return false;
        }

        int rowsAffected = artistRepository.deleteById(id);

        return rowsAffected > 0;
    }

    @Override
    public boolean archiveArtist(int id) {

        if (id <= 0) {
            System.out.println(
                    "Validation Error: Artist ID must be greater than 0."
            );
            return false;
        }

        int rowsAffected = artistRepository.archiveById(id);

        return rowsAffected > 0;
    }

    @Override
    public boolean restoreArtist(int id) {

        if (id <= 0) {
            System.out.println(
                    "Validation Error: Artist ID must be greater than 0."
            );
            return false;
        }

        int rowsAffected = artistRepository.restoreById(id);

        return rowsAffected > 0;
    }

    @Override
    public List<Artist> searchArtists(String keyword) {

        // Guard Clause
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println(
                    "Validation Error: Search keyword is required."
            );
            return Collections.emptyList();
        }

        return artistRepository.searchByName(keyword.trim());
    }

    private boolean isValidName(String name) {
        return name != null
                && !name.trim().isEmpty()
                && name.trim().length() <= MAX_ARTIST_NAME_LENGTH;
    }
}
