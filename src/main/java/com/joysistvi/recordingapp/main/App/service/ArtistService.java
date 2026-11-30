
package com.joysistvi.recordingapp.main.App.service;

import com.joysistvi.recordingapp.main.App.model.Artist;
import java.util.List;

public interface ArtistService {

    List<Artist> getAllActiveArtists();

    boolean createArtist(String name);
}
