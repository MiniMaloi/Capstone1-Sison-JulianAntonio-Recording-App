
package com.joysistvi.recordingapp.main.App.repository;

import com.joysistvi.recordingapp.main.App.model.Artist;
import java.util.List;

public interface ArtistRepository {

    List<Artist> findAllActive();

    int save(Artist artist);
}
