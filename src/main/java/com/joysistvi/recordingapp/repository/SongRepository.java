
package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.model.Song;

import java.util.List;

public interface SongRepository {

    List<Song> findAllActive();

    List<Song> findAllArchived();

    int save(Song song);

    int update(Song song);

    int deleteById(int id);

    int archiveById(int id);

    int restoreById(int id);

    List<Song> searchByTitle(String keyword);
}
