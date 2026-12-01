
package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.Artist;
import com.joysistvi.recordingapp.repository.ArtistRepository;

import java.util.List;

public class ArtistServiceImpl implements ArtistService {

    private final ArtistRepository artistRepository;

    public ArtistServiceImpl(ArtistRepository artistRepository) {
        this.artistRepository = artistRepository;
    }

    @Override
    public List<Artist> getAllActiveArtists() {
        return artistRepository.findAllActive();
    }

    @Override
    public boolean createArtist(String name) {

        // Guard clause
        if (name == null || name.trim().isEmpty()) {
            System.out.println(
                    "Validation Error: Artist name is required."
            );
            return false;
        }

        Artist artist = new Artist(name.trim());

        int rowsAffected = artistRepository.save(artist);

        return rowsAffected > 0;
    }
}
