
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
    public List<Artist> getAllArchivedArtists() {

        return artistRepository.findAllArchived();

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

    @Override
    public boolean updateArtist(int id, String name){
        //Guard Clause
        if (id <= 0) {
            System.out.println(
                    "Validation Error: Artist ID is Invalid"
            );
            return false;
        }
        if (name == null || name.trim().isEmpty()) {
            System.out.println(
                    "Validation Error: Artist name is Invalid"
            );
            return false;
        }

        Artist artist = new Artist();
        artist.setId(id);
        artist.setName(name.trim());

            int rowsAffected = artistRepository.update(artist);

            return rowsAffected > 0;
        }

    @Override
    public boolean deleteArtist(int id) {
        if(id <= 0){
            System.out.println(
                    "Validation Error: Artist ID is Invalid"
            );
            return false;
        }

        int rowsAffected = artistRepository.deleteById(id);

        return rowsAffected > 0;
    }

    @Override
    public boolean archiveArtist(int id) {
        if(id <= 0){
            System.out.println(
                    "Validation Error: Artist ID is Invalid"
            );
            return false;
        }

        int rowsAffected = artistRepository.archiveById(id);

        return rowsAffected > 0;
    }

    @Override
    public boolean restoreArtist(int id) {
        if(id <= 0){
            System.out.println(
                    "Validation Error: Artist ID is Invalid"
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
            return java.util.Collections.emptyList();
        }

        return artistRepository.searchByName(keyword.trim());
    }



}
