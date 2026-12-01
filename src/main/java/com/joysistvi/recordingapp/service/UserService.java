
package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.User;

import java.util.List;

public interface UserService {
    List<User> getAllActiveUsers();

    List<User> getAllArchivedUsers();

    User getUserById(int id);

    boolean createUser(
            String username,
            String password,
            String email
    );

    User loginUser(
            String username,
            String password
    );

    boolean updateUser(
            int id,
            String username,
            String email
    );

    boolean deleteUser(int id);

    boolean archiveUser(int id);

    boolean restoreUser(int id);

    List<User> searchUsers(String keyword);
}
