
package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.model.User;

import java.util.List;

public interface UserRepository {
    List<User> findAllActive();

    List<User> findAllArchived();

    User findById(int id);

    User findByUsername(String username);

    User findByEmail(String email);

    // CRUD operations
    int save(User user);

    int update(User user);

    int deleteById(int id);

    int archiveById(int id);

    int restoreById(int id);

    // Search
    List<User> searchByUsernameOrEmail(String keyword);
}
