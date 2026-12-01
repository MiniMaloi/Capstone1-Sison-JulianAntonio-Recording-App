
package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.model.Album;

import java.util.List;

public interface AlbumRepository {
    List<Album> findAllActive();

    List<Album> findAllArchived();

    int save(Album album);

    int update(Album album);

    int deleteById(int id);

    int archiveById(int id);

    int restoreById(int id);

    List<Album> searchByName(String keyword);
}
