
package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.model.Artist;
import java.util.List;

public interface ArtistRepository {

    List<Artist> findAllActive();

    List<Artist> findAllArchived();

    int save(Artist artist);

    int update(Artist artist);

    int deleteById(int id);

    int archiveById(int id);

    int restoreById(int id);

    List<Artist> searchByName(String keyword);
}
